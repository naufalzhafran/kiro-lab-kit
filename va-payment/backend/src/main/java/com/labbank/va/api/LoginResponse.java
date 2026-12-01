package com.labbank.va.api;

public record LoginResponse(String token, String fullName, String role) {
}
