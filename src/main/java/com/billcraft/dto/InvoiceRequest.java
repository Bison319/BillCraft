package com.billcraft.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class InvoiceRequest {
    @NotNull private Long customerId;
    private LocalDate dueDate;
    private String notes;
    @NotNull @Size(min = 1) private List<InvoiceItemRequest> items;

    @Data
    public static class InvoiceItemRequest {
        private Long productId;
        private String productName;
        @NotNull @Min(1) private Integer quantity;
        @NotNull @DecimalMin("0.01") private BigDecimal unitPrice;
        @NotNull @DecimalMin("0") private BigDecimal gstPercentage;
    }
}
