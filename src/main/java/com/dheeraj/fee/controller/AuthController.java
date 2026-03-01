	package com.dheeraj.fee.controller;

	import com.dheeraj.fee.entity.Student;
	import com.dheeraj.fee.repository.StudentRepository;
	import com.dheeraj.fee.service.JwtUtil;
	import org.springframework.security.crypto.bcrypt.
	        BCryptPasswordEncoder;
	import org.springframework.web.bind.annotation.*;

	@RestController
	@RequestMapping("/auth")
	public class AuthController {

	    private final StudentRepository repository;
	    private final BCryptPasswordEncoder encoder;
	    private final JwtUtil jwtUtil;

	    public AuthController(StudentRepository repository,
	                          BCryptPasswordEncoder encoder,
	                          JwtUtil jwtUtil) {
	        this.repository = repository;
	        this.encoder = encoder;
	        this.jwtUtil = jwtUtil;
	    }

	    @PostMapping("/register")
	    public String register(@RequestBody Student student) {

	        if(repository.findByEmail(student.getEmail()).isPresent()){
	            return "Email already exists!";
	        }

	        student.setPassword(encoder.encode(student.getPassword()));
	        student.setRole("ROLE_STUDENT");
	        student.setTotalFee(2000);
	        student.setPaidAmount(0);

	        repository.save(student);

	        return "Registered Successfully";
	    }	    

	    @PostMapping("/login")
	    public String login(@RequestBody Student request) {

	        Student student =
	                repository.findByEmail(request.getEmail())
	                        .orElseThrow();

	        if (!encoder.matches(
	                request.getPassword(),
	                student.getPassword()))
	            return "Invalid Credentials";

	        return jwtUtil.generateToken(student.getEmail());
	    }
}
