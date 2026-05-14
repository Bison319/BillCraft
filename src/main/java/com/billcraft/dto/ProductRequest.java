package com.billcraft.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequest {
    @NotBlank private String productName;
    @NotBlank private String category;
    @NotNull @DecimalMin("0.01") private BigDecimal unitPrice;
    @NotNull @DecimalMin("0") private BigDecimal gstPercentage;
    @NotNull @Min(0) private Integer stockQuantity;
}
