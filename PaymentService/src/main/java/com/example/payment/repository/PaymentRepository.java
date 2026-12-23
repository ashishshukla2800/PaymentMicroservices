package com.example.payment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.payment.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, String> {

}

//How does Spring Boot execute CRUD operations when we haven't written any implementation class?
//Answer: Spring Data JPA creates a runtime proxy implementation of the repository interface and delegates database operations through the JPA provider, typically Hibernate.