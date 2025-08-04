package com.voiddeckfootball.footballprediction.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
    @NotBlank
    @Size(min = 3, max = 50)
    String username,
    
    @NotBlank
    @Email
    String email,
    
    @Size(max = 50)
    String firstName,
    
    @Size(max = 50)
    String lastName,
    
    @NotBlank
    @Size(min = 6, max = 100)
    String password
) {}