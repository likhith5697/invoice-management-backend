package com.example.invoiceapp.Service;

import com.example.invoiceapp.Models.Customer;
import com.example.invoiceapp.Models.Invoice;
import com.example.invoiceapp.Models.InvoiceItem;
import com.example.invoiceapp.Repositories.CustomerRepository;
import com.example.invoiceapp.Repositories.InvoiceRepository;
import com.example.invoiceapp.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CsvService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;

    public void processCsv(MultipartFile csvFile) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(csvFile.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;
            List<String[]> rows = new ArrayList<>();

            // Step 1: Read CSV
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.toLowerCase().contains("invoice")) {
                    continue; // skip header
                }

                String[] data = line.split(",");
                if (data.length < 5) {
                    throw new ValidationException("Invalid data format at line " + lineNumber);
                }
                rows.add(data);
            }

            // Step 2: Group by invoice number
            Map<String, List<String[]>> groupedInvoices = rows.stream()
                    .collect(Collectors.groupingBy(row -> row[0].trim()));

            // Step 3: Process grouped invoices
            for (Map.Entry<String, List<String[]>> entry : groupedInvoices.entrySet()) {
                String invoiceNumber = entry.getKey();
                List<String[]> invoiceLines = entry.getValue();

                // Fetch customer for the invoice
                Long customerId = Long.parseLong(invoiceLines.get(0)[1].trim());
                Customer customer = customerRepository.findById(customerId)
                        .orElseThrow(() -> new ValidationException("Customer not found: " + customerId));

                // Create invoice entity
                Invoice invoice = new Invoice();
                invoice.setInvoiceNumber(invoiceNumber);
                invoice.setCustomer(customer);
                invoice.setDate(LocalDate.now());

                // Prepare items
                List<InvoiceItem> invoiceItems = new ArrayList<>();
                double totalAmount = 0.0;

                for (String[] data : invoiceLines) {
                    String description = data[2].trim();
                    int quantity = Integer.parseInt(data[3].trim());
                    double price = Double.parseDouble(data[4].trim());

                    if (quantity <= 0 || price <= 0)
                        throw new ValidationException("Invalid quantity/price for invoice " + invoiceNumber);

                    InvoiceItem item = new InvoiceItem();
                    item.setDescription(description);
                    item.setQuantity(quantity);
                    item.setPrice(price);
                    item.setTotal(quantity * price);
                    item.setInvoice(invoice);

                    invoiceItems.add(item);
                    totalAmount += item.getTotal();
                }

                invoice.setItems(invoiceItems);
                invoice.setTotalAmount(totalAmount);

                // Save everything (cascade takes care of items)
                invoiceRepository.save(invoice);
            }

        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new ValidationException("Error processing file: " + e.getMessage());
        }
    }
}
