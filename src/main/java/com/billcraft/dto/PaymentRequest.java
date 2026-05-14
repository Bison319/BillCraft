package com.billcraft.dto;

import com.billcraft.domain.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {
    @NotNull private Long invoiceId;
    @NotNull private Long customerId;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    @NotNull private PaymentMethod paymentMethod;
    private String transactionReference;
    private String notes;
}
