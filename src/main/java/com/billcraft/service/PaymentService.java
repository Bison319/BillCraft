package com.billcraft.service;

import com.billcraft.domain.entity.*;
import com.billcraft.dto.PaymentRequest;
import com.billcraft.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceService invoiceService;

    @Transactional
    public Payment recordPayment(PaymentRequest req) {
        Invoice invoice = invoiceRepository.findById(req.getInvoiceId())
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
        Customer customer = customerRepository.findById(req.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        if (invoice.getPendingAmount().compareTo(req.getAmount()) < 0) {
            throw new IllegalArgumentException("Payment amount exceeds pending amount");
        }

        Payment payment = Payment.builder()
                .invoice(invoice)
                .customer(customer)
                .amount(req.getAmount())
                .paymentMethod(req.getPaymentMethod())
                .transactionReference(req.getTransactionReference())
                .notes(req.getNotes())
                .build();
        paymentRepository.save(payment);

        BigDecimal totalPaid = paymentRepository.sumByInvoiceId(invoice.getId());
        invoiceService.updatePaidAmount(invoice.getId(), totalPaid);

        return payment;
    }

    public List<Payment> getByInvoice(Long invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId);
    }

    public List<Payment> getByCustomer(Long customerId) {
        return paymentRepository.findByCustomerId(customerId);
    }

    public List<Payment> getByDateRange(LocalDateTime start, LocalDateTime end) {
        return paymentRepository.findByCreatedAtBetween(start, end);
    }

    public List<Payment> getAll() {
        return paymentRepository.findAll();
    }
}
