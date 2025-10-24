package com.example.invoiceapp.Repositories;

import com.example.invoiceapp.Models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {}
