package com.example.invoiceapp.Service;

import com.example.invoiceapp.Models.Invoice;
import com.example.invoiceapp.Models.InvoiceItem;
import com.example.invoiceapp.Repositories.CustomerRepository;
import com.example.invoiceapp.Repositories.InvoiceRepository;
import com.example.invoiceapp.exception.ValidationException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ValidationException("Invoice not found with id: " + id));
    }

    @Transactional
    public Invoice createInvoice(Invoice invoice){
        validateInvoice(invoice);
        double totalAmount = 0;
        for(InvoiceItem item:invoice.getItems()){
            if(item.getQuantity() == null || item.getPrice() == null){
                throw new ValidationException("Invalid item quantity or item price");
            }
            item.setTotal(item.getPrice() * item.getQuantity());
            item.setInvoice(invoice);
            totalAmount += item.getTotal();
        }
        invoice.setTotalAmount(totalAmount);
        if(invoiceRepository.existsByInvoiceNumber(invoice.getInvoiceNumber())){
            throw new ValidationException("Invoice number already exists");
        }
        if(invoice.getCustomer() == null || !customerRepository.existsById(invoice.getCustomer().getId())){
            throw new ValidationException("Customer not found");
        }
        return invoiceRepository.save(invoice);
    }
    @Transactional
    public Invoice updateInvoice(Long id, Invoice invoiceDetails) {
        Invoice invoice = getInvoiceById(id);
        validateInvoice(invoiceDetails);

        invoice.setInvoiceNumber(invoiceDetails.getInvoiceNumber());
        invoice.setDate(invoiceDetails.getDate());
        invoice.setCustomer(invoiceDetails.getCustomer());

        invoice.getItems().clear();
        double totalAmount = 0;
        for (InvoiceItem item : invoiceDetails.getItems()) {
            item.setInvoice(invoice);
            item.setTotal(item.getQuantity() * item.getPrice());
            invoice.getItems().add(item);
            totalAmount += item.getTotal();
        }
        invoice.setTotalAmount(totalAmount);

        return invoiceRepository.save(invoice);
    }

    public void deleteInvoice(Long id) {
        Invoice invoice = getInvoiceById(id);
        invoiceRepository.delete(invoice);
    }


    public void validateInvoice(Invoice invoice){
        if(invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().isEmpty()){
            throw new ValidationException("Invoice number not found");
        }
        if(invoice.getItems() == null || invoice.getItems().isEmpty()){
            throw new ValidationException("Invoice must have at least one item");
        }
        if(invoice.getCustomer() == null){
            throw new ValidationException("Customer not found");
        }
    }
}
