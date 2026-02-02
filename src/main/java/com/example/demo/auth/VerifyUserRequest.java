package com.example.demo.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyUserRequest {
    @NotBlank(message = "Email is required")
    @Email
    private String email;
    
    @NotBlank(message = "Code is required")
    private String code;
}
