package com.dheeraj.fee.controller;

import com.dheeraj.fee.entity.Payment;
import com.dheeraj.fee.entity.Student;
import com.dheeraj.fee.repository.PaymentRepository;
import com.dheeraj.fee.repository.StudentRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final RazorpayClient razorpayClient;

    @Value("${razorpay.secret}")
    private String secret;

    public PaymentController(PaymentRepository paymentRepository,
                             StudentRepository studentRepository,
                             RazorpayClient razorpayClient) {
        this.paymentRepository = paymentRepository;
        this.studentRepository = studentRepository;
        this.razorpayClient = razorpayClient;
    }

    // ✅ CREATE ORDER
    @PostMapping("/create-order")
    public Map<String, Object> createOrder(@RequestParam int amount) throws Exception {

        JSONObject options = new JSONObject();
        options.put("amount", amount * 100); // amount in paise
        options.put("currency", "INR");
        options.put("receipt", "txn_" + System.currentTimeMillis());

        Order order = razorpayClient.orders.create(options);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.get("id"));
        response.put("amount", order.get("amount"));

        return response;
    }

    // ✅ VERIFY + SAVE PAYMENT
    @PostMapping("/verify")
    public String verifyPayment(@RequestBody Payment payment,
                                @AuthenticationPrincipal UserDetails userDetails) throws Exception {

        boolean isValid = verifySignature(
                payment.getOrderId(),
                payment.getPaymentId(),
                payment.getSignature()
        );

        if (!isValid) {
            return "Payment Tampered!";
        }

        // Get logged in student
        Student student = studentRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow();

        payment.setStudentId(student.getId());
        payment.setStatus("SUCCESS");

        paymentRepository.save(payment);

        // Update student paid amount
        student.setPaidAmount(student.getPaidAmount() + payment.getAmount());
        studentRepository.save(student);

        return "Payment Successful & Saved";
    }

    // ✅ SIGNATURE VERIFICATION
    private boolean verifySignature(String orderId,
                                    String paymentId,
                                    String razorpaySignature) throws Exception {

        String payload = orderId + "|" + paymentId;

        Mac sha256 = Mac.getInstance("HmacSHA256");
        SecretKeySpec keySpec =
                new SecretKeySpec(secret.getBytes(), "HmacSHA256");

        sha256.init(keySpec);

        byte[] hash = sha256.doFinal(payload.getBytes());

        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }

        String generatedSignature = sb.toString();

        return generatedSignature.equals(razorpaySignature);
    }
}