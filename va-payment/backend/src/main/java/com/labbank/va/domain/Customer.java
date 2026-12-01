package com.labbank.va.domain;

public record Customer(
        long id,
        String username,
        String passwordSha1,
        String fullName,
        String phone,
        String nik,
        String accountNumber,
        String role) {

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
