package com.billcraft.config;

import com.billcraft.domain.entity.*;
import com.billcraft.domain.enums.*;
import com.billcraft.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            String encoded = passwordEncoder.encode("password123");
            userRepository.save(User.builder().username("admin").password(encoded).fullName("System Admin").email("admin@billcraft.com").role(Role.ADMIN).active(true).build());
            userRepository.save(User.builder().username("manager1").password(encoded).fullName("Manager One").email("manager@billcraft.com").role(Role.MANAGER).active(true).build());
            userRepository.save(User.builder().username("cashier1").password(encoded).fullName("Cashier One").email("cashier@billcraft.com").role(Role.CASHIER).active(true).build());
            userRepository.save(User.builder().username("accountant1").password(encoded).fullName("Accountant One").email("accountant@billcraft.com").role(Role.ACCOUNTANT).active(true).build());
        }

        // Seed 100 invoices with payments after data.sql customers/products are loaded
        if (invoiceRepository.count() == 0) {
            seedInvoicesAndPayments();
        }
    }

    private void seedInvoicesAndPayments() {
        List<Customer> customers = customerRepository.findAll();
        List<Product> products = productRepository.findAll();
        if (customers.isEmpty() || products.isEmpty()) return;

        Random rng = new Random(42);
        PaymentMethod[] methods = PaymentMethod.values();
        int invoiceNum = 1000;

        for (int i = 0; i < 100; i++) {
            Customer cust = customers.get(rng.nextInt(customers.size()));
            int itemCount = 1 + rng.nextInt(4); // 1-4 items per invoice

            Invoice invoice = Invoice.builder()
                    .invoiceNumber("INV-" + (++invoiceNum))
                    .customer(cust)
                    .invoiceStatus(InvoiceStatus.DRAFT)
                    .paidAmount(BigDecimal.ZERO)
                    .dueDate(LocalDate.now().minusDays(rng.nextInt(90)).plusDays(rng.nextInt(60)))
                    .notes(i % 5 == 0 ? "Bulk order" : null)
                    .build();

            BigDecimal totalGst = BigDecimal.ZERO;
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (int j = 0; j < itemCount; j++) {
                Product prod = products.get(rng.nextInt(products.size()));
                int qty = 1 + rng.nextInt(10);
                BigDecimal price = prod.getUnitPrice();
                BigDecimal gstPct = prod.getGstPercentage();
                BigDecimal lineAmount = price.multiply(BigDecimal.valueOf(qty));
                BigDecimal itemGst = lineAmount.multiply(gstPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal itemTotal = lineAmount.add(itemGst);

                InvoiceItem item = InvoiceItem.builder()
                        .productId(prod.getId())
                        .productName(prod.getProductName())
                        .quantity(qty)
                        .unitPrice(price)
                        .gstPercentage(gstPct)
                        .gstAmount(itemGst)
                        .totalPrice(itemTotal)
                        .build();
                invoice.addItem(item);
                totalGst = totalGst.add(itemGst);
                totalAmount = totalAmount.add(itemTotal);
            }

            invoice.setGstAmount(totalGst);
            invoice.setTotalAmount(totalAmount);
            invoice.setPendingAmount(totalAmount);

            // Randomly set created date in last 90 days
            LocalDateTime createdAt = LocalDateTime.now().minusDays(rng.nextInt(90)).minusHours(rng.nextInt(12));
            invoice.setCreatedAt(createdAt);
            invoice.setUpdatedAt(createdAt);

            invoiceRepository.save(invoice);

            // ~70% of invoices get payments
            if (rng.nextInt(10) < 7) {
                int paymentCount = 1 + rng.nextInt(3); // 1-3 payments
                BigDecimal remaining = totalAmount;

                for (int p = 0; p < paymentCount && remaining.compareTo(BigDecimal.ZERO) > 0; p++) {
                    BigDecimal payAmt;
                    if (p == paymentCount - 1 && rng.nextBoolean()) {
                        payAmt = remaining; // full settlement
                    } else {
                        double pct = 0.2 + rng.nextDouble() * 0.6;
                        payAmt = remaining.multiply(BigDecimal.valueOf(pct)).setScale(2, RoundingMode.HALF_UP);
                    }
                    if (payAmt.compareTo(remaining) > 0) payAmt = remaining;

                    Payment payment = Payment.builder()
                            .invoice(invoice)
                            .customer(cust)
                            .amount(payAmt)
                            .paymentMethod(methods[rng.nextInt(methods.length)])
                            .transactionReference(generateRef(methods[rng.nextInt(methods.length)], rng))
                            .notes(null)
                            .build();
                    payment.setCreatedAt(createdAt.plusDays(rng.nextInt(15)).plusHours(rng.nextInt(8)));
                    paymentRepository.save(payment);

                    remaining = remaining.subtract(payAmt);
                }

                BigDecimal totalPaid = totalAmount.subtract(remaining);
                invoice.setPaidAmount(totalPaid);
                invoice.setPendingAmount(remaining);

                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    invoice.setInvoiceStatus(InvoiceStatus.PAID);
                    invoice.setPendingAmount(BigDecimal.ZERO);
                } else {
                    invoice.setInvoiceStatus(InvoiceStatus.PARTIALLY_PAID);
                }

                // Mark some overdue
                if (invoice.getDueDate() != null && invoice.getDueDate().isBefore(LocalDate.now())
                        && invoice.getInvoiceStatus() != InvoiceStatus.PAID) {
                    invoice.setInvoiceStatus(InvoiceStatus.OVERDUE);
                }
                invoiceRepository.save(invoice);
            }
        }
    }

    private String generateRef(PaymentMethod method, Random rng) {
        return switch (method) {
            case UPI -> "UPI" + (100000 + rng.nextInt(900000));
            case BANK_TRANSFER -> "NEFT" + (100000000 + rng.nextInt(900000000));
            case CARD -> "CARD" + (10000 + rng.nextInt(90000));
            case CASH -> "CASH-" + (1000 + rng.nextInt(9000));
        };
    }
}
