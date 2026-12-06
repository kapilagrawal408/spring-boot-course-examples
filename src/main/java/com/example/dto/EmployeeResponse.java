package com.example.dto;

import java.util.Set;

import com.example.model.AccountStatus;
import com.example.model.Authority;
import com.example.model.Employee;

import java.util.LinkedHashSet;
import java.util.stream.Collectors;

public record EmployeeResponse(
        Long id,
        String name,
        String email,
        AccountStatus accountStatus,
        Integer hierarchyLevel,
        Set<String> authorities
) {
    public static EmployeeResponse from(Employee employee) {
        Set<String> authorityNames = employee.getAuthorities().stream()
                .map(Authority::getName)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return new EmployeeResponse(
            employee.getId(),
            employee.getName(),
            employee.getEmail(),
            employee.getAccountStatus(),
            employee.getHierarchyLevel(),
            authorityNames
        );
    }
}