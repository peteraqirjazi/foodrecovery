package com.foodrecovery.dto;

// Approval is read-only and never bound from form input.
public record ProfileView<T>(T details, boolean approved) {}
