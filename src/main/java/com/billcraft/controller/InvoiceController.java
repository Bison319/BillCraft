package com.billcraft.controller;

import com.billcraft.domain.entity.Invoice;
import com.billcraft.domain.entity.Payment;
import com.billcraft.domain.enums.InvoiceStatus;
import com.billcraft.dto.InvoiceRequest;
import com.billcraft.repository.PaymentRepository;
import com.billcraft.repository.InvoiceRepository;
import com.billcraft.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;

    @GetMapping
    public ResponseEntity<Page<Invoice>> search(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate,
            Pageable pageable) {
        return ResponseEntity.ok(invoiceService.search(customerId, status, startDate, endDate, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getById(id));
    }

    @GetMapping("/pending-dues")
    public ResponseEntity<List<Invoice>> getPendingDues() {
        return ResponseEntity.ok(invoiceService.getPendingDues());
    }

    @PostMapping
    public ResponseEntity<Invoice> create(@Valid @RequestBody InvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceService.create(request));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Invoice> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.cancel(id));
    }

    @GetMapping(value = "/{id}/download", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> downloadInvoice(@PathVariable Long id) {
        Invoice inv = invoiceService.getById(id);
        List<Payment> payments = paymentRepository.findByInvoiceId(id);
        String html = buildInvoiceHtml(inv, payments);
        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"" + inv.getInvoiceNumber() + ".html\"")
                .body(html);
    }

    @GetMapping("/customer/{customerId}/filter")
    public ResponseEntity<Map<String, Object>> customerInvoices(
            @PathVariable Long customerId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) InvoiceStatus status) {
        LocalDateTime s = startDate != null ? LocalDate.parse(startDate).atStartOfDay() : null;
        LocalDateTime e = endDate != null ? LocalDate.parse(endDate).plusDays(1).atStartOfDay() : null;
        List<Invoice> invoices = invoiceRepository.findByCustomerFiltered(customerId, s, e, minAmount, maxAmount, status);

        List<Long> invIds = invoices.stream().map(Invoice::getId).toList();
        List<Payment> allPayments = invIds.isEmpty() ? List.of() : paymentRepository.findByInvoiceIdIn(invIds);

        Map<String, BigDecimal> paymentSplit = allPayments.stream()
                .collect(Collectors.groupingBy(p -> p.getPaymentMethod().name(),
                        Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)));

        BigDecimal totalAmount = invoices.stream().map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPaid = invoices.stream().map(Invoice::getPaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPending = invoices.stream().map(Invoice::getPendingAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("invoices", invoices);
        result.put("totalInvoices", invoices.size());
        result.put("totalAmount", totalAmount);
        result.put("totalPaid", totalPaid);
        result.put("totalPending", totalPending);
        result.put("paymentSplit", paymentSplit);
        result.put("totalPayments", allPayments.size());
        return ResponseEntity.ok(result);
    }

    @GetMapping(value = "/customer/{customerId}/download", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> downloadCustomerInvoices(
            @PathVariable Long customerId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) InvoiceStatus status) {
        LocalDateTime s = startDate != null ? LocalDate.parse(startDate).atStartOfDay() : null;
        LocalDateTime e = endDate != null ? LocalDate.parse(endDate).plusDays(1).atStartOfDay() : null;
        List<Invoice> invoices = invoiceRepository.findByCustomerFiltered(customerId, s, e, minAmount, maxAmount, status);
        List<Long> invIds = invoices.stream().map(Invoice::getId).toList();
        List<Payment> allPayments = invIds.isEmpty() ? List.of() : paymentRepository.findByInvoiceIdIn(invIds);
        String custName = invoices.isEmpty() ? "Customer" : invoices.get(0).getCustomer().getCustomerName();
        String html = buildCustomerInvoicesHtml(custName, invoices, allPayments);
        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"" + custName.replaceAll("\\s+", "_") + "_invoices.html\"")
                .body(html);
    }

    private String buildInvoiceHtml(Invoice inv, List<Payment> payments) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>").append(inv.getInvoiceNumber()).append("</title>");
        sb.append("<style>*{margin:0;padding:0;box-sizing:border-box}body{font-family:Arial,sans-serif;padding:30px;color:#333;max-width:800px;margin:0 auto}");
        sb.append(".header{text-align:center;border-bottom:3px solid #2d5016;padding-bottom:20px;margin-bottom:20px}");
        sb.append(".header h1{color:#2d5016;font-size:28px}.header h2{color:#666;font-size:16px;margin-top:5px}");
        sb.append(".info-grid{display:flex;justify-content:space-between;margin-bottom:20px}.info-box h4{color:#2d5016;margin-bottom:5px}");
        sb.append(".info-box p{font-size:13px;line-height:1.6}");
        sb.append("table{width:100%;border-collapse:collapse;margin-top:10px}th{background:#2d5016;color:#fff;padding:10px;text-align:left;font-size:13px}");
        sb.append("td{padding:8px 10px;border-bottom:1px solid #ddd;font-size:13px}.right{text-align:right}");
        sb.append(".totals{margin-top:20px;text-align:right}.totals p{margin:4px 0;font-size:14px}.totals .grand{font-size:18px;font-weight:bold;color:#2d5016}");
        sb.append(".payments{margin-top:25px}.payments h3{color:#2d5016;margin-bottom:10px}");
        sb.append(".badge{padding:3px 10px;border-radius:12px;font-size:12px;color:#fff}");
        sb.append(".badge-DRAFT{background:#3b82f6}.badge-PAID{background:#22c55e}.badge-PARTIALLY_PAID{background:#f59e0b}.badge-OVERDUE{background:#ef4444}");
        sb.append(".footer{margin-top:30px;text-align:center;font-size:12px;color:#999;border-top:1px solid #ddd;padding-top:15px}");
        sb.append("@media print{body{padding:15px}.no-print{display:none}}</style></head><body>");
        sb.append("<button class='no-print' onclick='window.print()' style='float:right;padding:8px 16px;background:#2d5016;color:#fff;border:none;border-radius:4px;cursor:pointer'>🖨 Print</button>");
        sb.append("<div class='header'><h1>🪵 BillCraft</h1><h2>TAX INVOICE</h2></div>");
        sb.append("<div class='info-grid'><div class='info-box'><h4>Bill To:</h4>");
        sb.append("<p><strong>").append(esc(inv.getCustomer().getCustomerName())).append("</strong><br>");
        sb.append(esc(inv.getCustomer().getMobileNumber())).append("<br>");
        if (inv.getCustomer().getAddress() != null) sb.append(esc(inv.getCustomer().getAddress())).append("<br>");
        if (inv.getCustomer().getGstNumber() != null) sb.append("GST: ").append(esc(inv.getCustomer().getGstNumber()));
        sb.append("</p></div><div class='info-box' style='text-align:right'><h4>Invoice Details:</h4>");
        sb.append("<p>Invoice #: <strong>").append(inv.getInvoiceNumber()).append("</strong><br>");
        sb.append("Date: ").append(inv.getCreatedAt() != null ? inv.getCreatedAt().toLocalDate() : "-").append("<br>");
        sb.append("Due: ").append(inv.getDueDate() != null ? inv.getDueDate() : "N/A").append("<br>");
        sb.append("Status: <span class='badge badge-").append(inv.getInvoiceStatus()).append("'>").append(inv.getInvoiceStatus()).append("</span>");
        sb.append("</p></div></div>");

        sb.append("<table><thead><tr><th>#</th><th>Product</th><th class='right'>Qty</th><th class='right'>Unit Price</th><th class='right'>GST%</th><th class='right'>GST Amt</th><th class='right'>Total</th></tr></thead><tbody>");
        int i = 1;
        for (var item : inv.getItems()) {
            sb.append("<tr><td>").append(i++).append("</td><td>").append(esc(item.getProductName()))
              .append("</td><td class='right'>").append(item.getQuantity())
              .append("</td><td class='right'>₹").append(fmt(item.getUnitPrice()))
              .append("</td><td class='right'>").append(item.getGstPercentage()).append("%")
              .append("</td><td class='right'>₹").append(fmt(item.getGstAmount()))
              .append("</td><td class='right'>₹").append(fmt(item.getTotalPrice()))
              .append("</td></tr>");
        }
        sb.append("</tbody></table>");
        sb.append("<div class='totals'><p>Subtotal: ₹").append(fmt(inv.getTotalAmount().subtract(inv.getGstAmount())))
          .append("</p><p>GST: ₹").append(fmt(inv.getGstAmount()))
          .append("</p><p class='grand'>Grand Total: ₹").append(fmt(inv.getTotalAmount()))
          .append("</p><p>Paid: ₹").append(fmt(inv.getPaidAmount()))
          .append("</p><p>Pending: ₹").append(fmt(inv.getPendingAmount())).append("</p></div>");

        if (!payments.isEmpty()) {
            sb.append("<div class='payments'><h3>Payment History</h3><table><thead><tr><th>Date</th><th>Method</th><th class='right'>Amount</th><th>Reference</th></tr></thead><tbody>");
            for (var p : payments) {
                sb.append("<tr><td>").append(p.getCreatedAt() != null ? p.getCreatedAt().toLocalDate() : "-")
                  .append("</td><td>").append(p.getPaymentMethod())
                  .append("</td><td class='right'>₹").append(fmt(p.getAmount()))
                  .append("</td><td>").append(p.getTransactionReference() != null ? esc(p.getTransactionReference()) : "-")
                  .append("</td></tr>");
            }
            Map<String, BigDecimal> split = payments.stream().collect(Collectors.groupingBy(
                p -> p.getPaymentMethod().name(), Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)));
            sb.append("</tbody></table><h4 style='margin-top:12px'>Payment Split:</h4>");
            split.forEach((method, amt) -> sb.append("<p>").append(method).append(": ₹").append(fmt(amt)).append("</p>"));
            sb.append("</div>");
        }

        sb.append("<div class='footer'><p>Thank you for your business! | Generated by BillCraft</p></div></body></html>");
        return sb.toString();
    }

    private String buildCustomerInvoicesHtml(String custName, List<Invoice> invoices, List<Payment> payments) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Invoices - ").append(esc(custName)).append("</title>");
        sb.append("<style>*{margin:0;padding:0;box-sizing:border-box}body{font-family:Arial,sans-serif;padding:30px;color:#333;max-width:900px;margin:0 auto}");
        sb.append(".header{text-align:center;border-bottom:3px solid #2d5016;padding-bottom:20px;margin-bottom:20px}");
        sb.append(".header h1{color:#2d5016}.summary{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin-bottom:20px}");
        sb.append(".summary-box{background:#f8f9fa;padding:15px;border-radius:8px;text-align:center}.summary-box h4{font-size:12px;color:#666;text-transform:uppercase}");
        sb.append(".summary-box p{font-size:20px;font-weight:bold;color:#2d5016;margin-top:5px}");
        sb.append("table{width:100%;border-collapse:collapse;margin-top:10px}th{background:#2d5016;color:#fff;padding:10px;text-align:left;font-size:13px}");
        sb.append("td{padding:8px 10px;border-bottom:1px solid #ddd;font-size:13px}.right{text-align:right}");
        sb.append(".split{margin:20px 0}.split h3{color:#2d5016;margin-bottom:10px}.split-grid{display:flex;gap:20px;flex-wrap:wrap}");
        sb.append(".split-item{background:#f0f9eb;padding:12px 20px;border-radius:8px;border-left:4px solid #2d5016}");
        sb.append(".split-item h5{font-size:12px;color:#666}.split-item p{font-size:18px;font-weight:bold;color:#2d5016}");
        sb.append("@media print{body{padding:15px}.no-print{display:none}}</style></head><body>");
        sb.append("<button class='no-print' onclick='window.print()' style='float:right;padding:8px 16px;background:#2d5016;color:#fff;border:none;border-radius:4px;cursor:pointer'>🖨 Print</button>");
        sb.append("<div class='header'><h1>🪵 BillCraft</h1><h2>Invoice Summary - ").append(esc(custName)).append("</h2></div>");

        BigDecimal totalAmt = invoices.stream().map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPaid = invoices.stream().map(Invoice::getPaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPending = invoices.stream().map(Invoice::getPendingAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        sb.append("<div class='summary'><div class='summary-box'><h4>Total Invoices</h4><p>").append(invoices.size())
          .append("</p></div><div class='summary-box'><h4>Total Amount</h4><p>₹").append(fmt(totalAmt))
          .append("</p></div><div class='summary-box'><h4>Total Paid</h4><p>₹").append(fmt(totalPaid))
          .append("</p></div><div class='summary-box'><h4>Total Pending</h4><p>₹").append(fmt(totalPending)).append("</p></div></div>");

        Map<String, BigDecimal> split = payments.stream().collect(Collectors.groupingBy(
            p -> p.getPaymentMethod().name(), Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)));
        if (!split.isEmpty()) {
            sb.append("<div class='split'><h3>Payment Method Split</h3><div class='split-grid'>");
            split.forEach((method, amt) -> sb.append("<div class='split-item'><h5>").append(method).append("</h5><p>₹").append(fmt(amt)).append("</p></div>"));
            sb.append("</div></div>");
        }

        sb.append("<h3 style='color:#2d5016;margin:15px 0'>All Invoices</h3>");
        sb.append("<table><thead><tr><th>Invoice #</th><th>Date</th><th class='right'>Amount</th><th class='right'>GST</th><th class='right'>Paid</th><th class='right'>Pending</th><th>Status</th></tr></thead><tbody>");
        for (var inv : invoices) {
            sb.append("<tr><td>").append(inv.getInvoiceNumber())
              .append("</td><td>").append(inv.getCreatedAt() != null ? inv.getCreatedAt().toLocalDate() : "-")
              .append("</td><td class='right'>₹").append(fmt(inv.getTotalAmount()))
              .append("</td><td class='right'>₹").append(fmt(inv.getGstAmount()))
              .append("</td><td class='right'>₹").append(fmt(inv.getPaidAmount()))
              .append("</td><td class='right'>₹").append(fmt(inv.getPendingAmount()))
              .append("</td><td>").append(inv.getInvoiceStatus()).append("</td></tr>");
        }
        sb.append("</tbody></table>");
        sb.append("<div style='margin-top:30px;text-align:center;font-size:12px;color:#999;border-top:1px solid #ddd;padding-top:15px'>Generated by BillCraft</div></body></html>");
        return sb.toString();
    }

    private String esc(String s) { return s == null ? "" : s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); }
    private String fmt(BigDecimal n) { return n == null ? "0" : String.format("%,.2f", n); }
}
