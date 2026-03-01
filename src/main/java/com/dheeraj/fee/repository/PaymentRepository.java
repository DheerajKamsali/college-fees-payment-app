package com.dheeraj.fee.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dheeraj.fee.entity.Payment;


@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
	
	List<Payment> findByStudentId(Long studentId);
	long countByStatus(String status);

}
