package com.example.service;

import com.example.model.KycStatus;
import com.example.dto.CustomerResponse;

import java.util.List;

public interface CustomerService {
    CustomerResponse viewCustomerById(Long customerId);
    List<CustomerResponse> viewCustomers();
    CustomerResponse updateKycStatus(Long customerId, KycStatus kycStatus);
}
