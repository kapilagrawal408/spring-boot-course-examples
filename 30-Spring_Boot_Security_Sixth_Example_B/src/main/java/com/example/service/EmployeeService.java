package com.example.service;

import com.example.model.AccountStatus;
import com.example.dto.EmployeeResponse;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface EmployeeService extends UserDetailsService {
    EmployeeResponse viewEmployeeById(Long employeeId);

    List<EmployeeResponse> viewEmployees();
    
    EmployeeResponse grantAuthority(Long callerId, Long employeeId, String authorityName);

    EmployeeResponse revokeAuthority(Long callerId, Long employeeId, String authorityName);

    EmployeeResponse setExpired(Long callerId, Long employeeId);

    EmployeeResponse changeAccountStatus(Long callerId, Long employeeId, AccountStatus targetStatus);
}
