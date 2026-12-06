package com.example.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.AccountStatusUpdateRequest;
import com.example.dto.EmployeeResponse;
import com.example.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/employees")
@RequiredArgsConstructor
public class AdminEmployeeController {

    private final EmployeeService employeeService;

    @PostMapping("/{id}/grant/{authority}")
    public EmployeeResponse grant(@PathVariable Long id,
                                  @PathVariable String authority) {
        return employeeService.grantAuthority(id, authority);
    }

    @PostMapping("/{id}/revoke/{authority}")
    public EmployeeResponse revoke(@PathVariable Long id,
                                   @PathVariable String authority) {
        return employeeService.revokeAuthority(id, authority);
    }

    @PatchMapping("/{id}/expire")
    public EmployeeResponse expire(@PathVariable Long id) {
        return employeeService.setExpired(id);
    }

    @PatchMapping("/{id}/change_account_status")
    public EmployeeResponse changeStatus(@PathVariable Long id,
                                         @RequestBody AccountStatusUpdateRequest request) {
        return employeeService.changeAccountStatus(id, request.accountStatus());
    }
}