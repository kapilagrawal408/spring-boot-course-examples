package com.example.service;

import com.example.model.AccountStatus;
import com.example.dto.EmployeeResponse;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface EmployeeService extends UserDetailsService {
    EmployeeResponse viewEmployeeById(Long employeeId);

    List<EmployeeResponse> viewEmployees();
    
    EmployeeResponse grantAuthority(Long employeeId, String authorityName);

    EmployeeResponse revokeAuthority(Long employeeId, String authorityName);

    EmployeeResponse setExpired(Long employeeId);

    EmployeeResponse changeAccountStatus(Long employeeId, AccountStatus targetStatus);
}
