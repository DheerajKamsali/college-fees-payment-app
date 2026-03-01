package com.dheeraj.fee.controller;

import com.dheeraj.fee.repository.PaymentRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final PaymentRepository repository;

    public AdminController(PaymentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {

        Map<String, Object> map = new HashMap<>();

        map.put("total", repository.count());
        map.put("success",
                repository.countByStatus("SUCCESS"));
        map.put("failed",
                repository.countByStatus("FAILED"));

        return map;
    }
}