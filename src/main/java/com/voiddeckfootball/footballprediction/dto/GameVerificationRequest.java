package com.voiddeckfootball.footballprediction.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GameVerificationRequest(
    @NotNull
    Boolean verified,
    
    @Size(max = 1000)
    String adminNotes,
    
    @Size(max = 500)
    String reason
) {}