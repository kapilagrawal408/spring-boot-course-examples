package com.example.service;

import com.example.model.Customer;
import com.example.model.KycStatus;
import com.example.repository.CustomerRepository;
import com.example.dto.CustomerResponse;
import com.example.exception.CustomerNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse viewCustomerById(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        return CustomerResponse.from(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> viewCustomers() {
        return customerRepository.findAll().stream()
                .sorted(Comparator.comparing(Customer::getId))
                .map(CustomerResponse::from)
                .toList();
    }

    @Override
    public CustomerResponse updateKycStatus(Long customerId, KycStatus kycStatus) {
    		//The enum KycStatus only has two values. Jackson fails on anything else
    		//with 400 before the controller runs. No service-level validation needed.
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        customer.setKycStatus(kycStatus);

        // No save() call: customer is managed inside the transaction.
        // Dirty checking flushes the UPDATE on commit.
        return CustomerResponse.from(customer);
    }
}