package com.shopchain.application.dto;

public record CustomerDto(Long id, String fullName, String phone, String cardNumber, int points, String tier) { }
