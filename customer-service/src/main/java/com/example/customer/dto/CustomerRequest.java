package com.example.customer.dto;

import jakarta.validation.constraints.*;
public record CustomerRequest(@NotBlank(message="Name is required")String name,@Email @NotBlank(message="Name is required") String email){}