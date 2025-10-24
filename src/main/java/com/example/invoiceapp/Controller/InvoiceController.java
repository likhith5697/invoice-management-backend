package com.example.invoiceapp.Controller;

import com.example.invoiceapp.Models.Invoice;
import com.example.invoiceapp.Service.CsvService;
import com.example.invoiceapp.Service.InvoiceService;
import com.example.invoiceapp.exception.ValidationException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    @Autowired
    private final InvoiceService invoiceService;

    @Autowired
    private final CsvService csvService;

    @GetMapping
    public ResponseEntity<List<Invoice>> getAllInvoices(
            @RequestParam(required = false) String invoiceNumber,
            @RequestParam(required = false) Long customerId
    ) {
        List<Invoice> invoices;
        if(invoiceNumber != null && !invoiceNumber.isEmpty()) {
            invoices = invoiceService.getAllInvoices().stream()
                    .filter(inv -> inv.getInvoiceNumber().contains(invoiceNumber))
                    .toList();
        } else if(customerId != null) {
            invoices = invoiceService.getAllInvoices().stream()
                    .filter(inv -> inv.getCustomer().getId().equals(customerId))
                    .toList();
        } else {
            invoices = invoiceService.getAllInvoices();
        }
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getInvoiceById(id));
    }

    @PostMapping
    public ResponseEntity<Invoice> createInvoice(@RequestBody Invoice invoice) {
        return ResponseEntity.ok(invoiceService.createInvoice(invoice));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Invoice> updateInvoice(@PathVariable Long id, @RequestBody Invoice invoice) {
        return ResponseEntity.ok(invoiceService.updateInvoice(id, invoice));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }

    // CSV Upload Endpoint
    @PostMapping("/upload")
    public ResponseEntity<String> uploadCsv(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new ValidationException("File cannot be empty");
        }

        try {
            // call CSV parsing service
            // parse each row → create Invoice + InvoiceItems → save
            // return success message
            csvService.processCsv(file);
            return ResponseEntity.ok("CSV processed successfully");
        } catch (Exception e) {
            throw new RuntimeException("CSV processing failed: " + e.getMessage());
        }
    }
}