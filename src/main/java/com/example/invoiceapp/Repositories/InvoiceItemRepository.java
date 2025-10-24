package com.example.invoiceapp.Repositories;

import com.example.invoiceapp.Models.InvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {}