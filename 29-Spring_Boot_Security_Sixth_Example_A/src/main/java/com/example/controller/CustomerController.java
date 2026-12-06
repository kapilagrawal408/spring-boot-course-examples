package com.example.controller;

import com.example.model.KycStatus;
import com.example.service.CustomerService;
import com.example.dto.CustomerResponse;
import com.example.dto.KycUpdateRequest;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


//No ResponseEntity, all end-points will return 200
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public List<CustomerResponse> listCustomers() {
        return customerService.viewCustomers();
    }

    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        return customerService.viewCustomerById(id);
    }

    @PutMapping("/{id}/kyc")
    public CustomerResponse updateKyc(@PathVariable Long id,
                                      @RequestBody KycUpdateRequest kyc) {
        return customerService.updateKycStatus(id, kyc.kycStatus());
    }
}