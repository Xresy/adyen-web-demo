package com.example.adyenwebdemo.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SessionsFlowRequest {
    /** Amount in minor units (e.g. 1050 = EUR 10.50); converted once in the frontend. */
    @NotNull(message = "amount is required")
    @Positive(message = "amount must be greater than 0")
    private Long amount;

    @NotBlank(message = "currency is required")
    @Pattern(regexp = "[A-Z]{3}", message = "currency must be a 3-letter ISO code")
    private String currency;

    @NotBlank(message = "countryCode is required")
    @Pattern(regexp = "[A-Z]{2}", message = "countryCode must be a 2-letter ISO code")
    private String countryCode;

    private String returnUrl;
    private boolean enableRecurring;

    @NotBlank(message = "shopperReference is required")
    @Size(min = 3, message = "shopperReference must be at least 3 characters")
    private String shopperReference;
}
