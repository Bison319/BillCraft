package com.billcraft.controller;

import com.billcraft.domain.entity.Invoice;
import com.billcraft.domain.entity.Payment;
import com.billcraft.domain.enums.InvoiceStatus;
import com.billcraft.repository.InvoiceRepository;
import com.billcraft.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;

    @GetMapping("/sales/daily")
    public ResponseEntity<Map<String, Object>> dailySales(@RequestParam(required = false) String date) {
        LocalDate reportDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        LocalDateTime start = reportDate.atStartOfDay();
        LocalDateTime end = reportDate.plusDays(1).atStartOfDay();

        List<Payment> payments = paymentRepository.findByCreatedAtBetween(start, end);
        BigDecimal total = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> byMode = payments.stream()
                .collect(Collectors.groupingBy(p -> p.getPaymentMethod().name(),
                        Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)));

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("date", reportDate.toString());
        report.put("totalSales", total);
        report.put("totalTransactions", payments.size());
        report.put("paymentModeBreakdown", byMode);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/sales/monthly")
    public ResponseEntity<Map<String, Object>> monthlySales(
            @RequestParam int year, @RequestParam int month) {
        LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        List<Payment> payments = paymentRepository.findByCreatedAtBetween(start, end);
        BigDecimal total = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("year", year);
        report.put("month", month);
        report.put("totalSales", total);
        report.put("totalTransactions", payments.size());
        return ResponseEntity.ok(report);
    }

    @GetMapping("/outstanding-dues")
    public ResponseEntity<List<Map<String, Object>>> outstandingDues() {
        List<Invoice> pending = invoiceRepository.findPendingDues();
        List<Map<String, Object>> result = pending.stream().map(inv -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("invoiceId", inv.getId());
            m.put("invoiceNumber", inv.getInvoiceNumber());
            m.put("customerName", inv.getCustomer().getCustomerName());
            m.put("totalAmount", inv.getTotalAmount());
            m.put("paidAmount", inv.getPaidAmount());
            m.put("pendingAmount", inv.getPendingAmount());
            m.put("dueDate", inv.getDueDate());
            m.put("status", inv.getInvoiceStatus().name());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/gst")
    public ResponseEntity<List<Map<String, Object>>> gstReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        List<Invoice> invoices = invoiceRepository.findAll();
        if (startDate != null && endDate != null) {
            LocalDateTime s = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime e = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
            invoices = invoices.stream()
                    .filter(i -> i.getCreatedAt() != null && i.getCreatedAt().isAfter(s) && i.getCreatedAt().isBefore(e))
                    .toList();
        }
        List<Map<String, Object>> result = invoices.stream().map(inv -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("invoiceId", inv.getId());
            m.put("invoiceNumber", inv.getInvoiceNumber());
            m.put("invoiceDate", inv.getCreatedAt());
            m.put("totalAmount", inv.getTotalAmount());
            m.put("gstAmount", inv.getGstAmount());
            m.put("customerName", inv.getCustomer().getCustomerName());
            m.put("gstNumber", inv.getCustomer().getGstNumber());
            return m;
        }).toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/payment-analytics")
    public ResponseEntity<Map<String, Object>> paymentAnalytics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        List<Payment> payments;
        if (startDate != null && endDate != null) {
            LocalDateTime s = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime e = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
            payments = paymentRepository.findByCreatedAtBetween(s, e);
        } else {
            payments = paymentRepository.findAll();
        }

        Map<String, Long> countByMode = payments.stream()
                .collect(Collectors.groupingBy(p -> p.getPaymentMethod().name(), Collectors.counting()));
        Map<String, BigDecimal> amountByMode = payments.stream()
                .collect(Collectors.groupingBy(p -> p.getPaymentMethod().name(),
                        Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)));

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalPayments", payments.size());
        report.put("countByMode", countByMode);
        report.put("amountByMode", amountByMode);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        List<Invoice> all = invoiceRepository.findAll();
        List<Payment> allPayments = paymentRepository.findAll();

        BigDecimal totalSales = all.stream().map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPending = all.stream().map(Invoice::getPendingAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGst = all.stream().map(Invoice::getGstAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalSales", totalSales);
        report.put("pendingPayments", totalPending);
        report.put("gstCollected", totalGst);
        report.put("totalInvoices", all.size());
        report.put("totalPayments", allPayments.size());
        return ResponseEntity.ok(report);
    }
}
