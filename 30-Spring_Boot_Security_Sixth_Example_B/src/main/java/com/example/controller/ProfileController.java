package com.example.controller;

import com.example.service.EmployeeService;
import com.example.dto.EmployeeResponse;
import com.example.principal.EmployeePrincipal;
//import com.example.dto.UpdateProfileRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class ProfileController {

    private final EmployeeService employeeService;

    @GetMapping
    public EmployeeResponse getMe(@AuthenticationPrincipal EmployeePrincipal principal) {
        return employeeService.viewEmployeeById(principal.getId());
    }
}