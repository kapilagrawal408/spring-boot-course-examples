package com.example.dto;

import com.example.model.Customer;
import com.example.model.KycStatus;

public record CustomerResponse(Long id, String name, String email, KycStatus kycStatus) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getKycStatus()
        );
    }
}
