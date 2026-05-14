package com.billcraft.dto;

import com.billcraft.domain.enums.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank @Size(min = 3, max = 50) private String username;
    @NotBlank @Size(min = 6) private String password;
    @NotBlank private String fullName;
    @NotBlank @Email private String email;
    @NotNull private Role role;
}
