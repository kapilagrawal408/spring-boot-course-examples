package com.example.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.AccountStatusUpdateRequest;
import com.example.dto.EmployeeResponse;
import com.example.principal.EmployeePrincipal;
import com.example.service.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/employees")
@RequiredArgsConstructor
public class AdminEmployeeController {

    private final EmployeeService employeeService;

	@PostMapping("/{id}/grant/{authority}")
	public EmployeeResponse grant(@AuthenticationPrincipal EmployeePrincipal principal, @PathVariable Long id,
	                              @PathVariable String authority) {
	    return employeeService.grantAuthority(principal.getId(), id, authority);
	}
	
	@PostMapping("/{id}/revoke/{authority}")
	public EmployeeResponse revoke(@AuthenticationPrincipal EmployeePrincipal principal, @PathVariable Long id,
	                               @PathVariable String authority) {
	    return employeeService.revokeAuthority(principal.getId(), id, authority);
	}
	
	@PatchMapping("/{id}/expire")
	public EmployeeResponse expire(@AuthenticationPrincipal EmployeePrincipal principal, @PathVariable Long id) {
	    return employeeService.setExpired(principal.getId(), id);
	}
	
	@PatchMapping("/{id}/change_account_status")
	public EmployeeResponse changeStatus(@AuthenticationPrincipal EmployeePrincipal principal, @PathVariable Long id,
	                                     @RequestBody AccountStatusUpdateRequest request) {
	    return employeeService.changeAccountStatus(principal.getId(), id, request.accountStatus());
	}
}