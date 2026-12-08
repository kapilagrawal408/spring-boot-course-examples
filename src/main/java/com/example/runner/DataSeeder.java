package com.example.runner;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.constants.AuthorityNames;
import com.example.model.AccountStatus;
import com.example.model.Authority;
import com.example.model.Customer;
import com.example.model.Employee;
import com.example.model.KycStatus;
import com.example.repository.AuthorityRepository;
import com.example.repository.CustomerRepository;
import com.example.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final String RAW_SEED_PASSWORD = "1234";

    private final AuthorityRepository authorityRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (employeeRepository.count() > 0) {
            return;
        }

        Map<String, Authority> authorities = seedAuthorities();
        seedEmployees(authorities);
        seedCustomers();
    }

    private Map<String, Authority> seedAuthorities() {
        List<Authority> authorities = List.of(
                new Authority(AuthorityNames.ROLE_TELLER),
                new Authority(AuthorityNames.ROLE_MANAGER),
                new Authority(AuthorityNames.ROLE_ADMIN),
                new Authority(AuthorityNames.VIEW_EMPLOYEES),
                new Authority(AuthorityNames.VERIFY_KYC),
                new Authority(AuthorityNames.SUSPEND_RESTORE_ACCOUNT),
                new Authority(AuthorityNames.EXPIRE_ACCOUNT),
                new Authority(AuthorityNames.GRANT_REVOKE_AUTHORITY)
        );

        return authorityRepository.saveAll(authorities).stream()
                .collect(Collectors.toMap(Authority::getName, Function.identity()));
    }

    private void seedEmployees(Map<String, Authority> a) {
        String hash = passwordEncoder.encode(RAW_SEED_PASSWORD);

        Employee firstAdmin = new Employee(
                "first_bank_admin", "first_admin@bank.com", hash,
                AccountStatus.ACTIVE, 3);
        firstAdmin.addAuthority(a.get(AuthorityNames.ROLE_ADMIN));
        firstAdmin.addAuthority(a.get(AuthorityNames.VIEW_EMPLOYEES));
        firstAdmin.addAuthority(a.get(AuthorityNames.VERIFY_KYC));
        firstAdmin.addAuthority(a.get(AuthorityNames.SUSPEND_RESTORE_ACCOUNT));
        firstAdmin.addAuthority(a.get(AuthorityNames.EXPIRE_ACCOUNT));
        firstAdmin.addAuthority(a.get(AuthorityNames.GRANT_REVOKE_AUTHORITY));

        Employee secondAdmin = new Employee(
                "second_bank_admin", "second_admin@bank.com", hash,
                AccountStatus.ACTIVE, 3);
        secondAdmin.addAuthority(a.get(AuthorityNames.ROLE_ADMIN));
        secondAdmin.addAuthority(a.get(AuthorityNames.VIEW_EMPLOYEES));
        secondAdmin.addAuthority(a.get(AuthorityNames.VERIFY_KYC));
        secondAdmin.addAuthority(a.get(AuthorityNames.SUSPEND_RESTORE_ACCOUNT));
        secondAdmin.addAuthority(a.get(AuthorityNames.EXPIRE_ACCOUNT));
        secondAdmin.addAuthority(a.get(AuthorityNames.GRANT_REVOKE_AUTHORITY));

        Employee manager = new Employee(
                "bank_manager", "manager@bank.com", hash,
                AccountStatus.ACTIVE, 2);
        manager.addAuthority(a.get(AuthorityNames.ROLE_MANAGER));
        manager.addAuthority(a.get(AuthorityNames.VERIFY_KYC));
        manager.addAuthority(a.get(AuthorityNames.VIEW_EMPLOYEES));

        Employee teller1 = new Employee(
                "bank_teller1", "teller1@bank.com", hash,
                AccountStatus.ACTIVE, 1);
        teller1.addAuthority(a.get(AuthorityNames.ROLE_TELLER));

        Employee teller2 = new Employee(
                "bank_teller2", "teller2@bank.com", hash,
                AccountStatus.ACTIVE, 1);
        teller2.addAuthority(a.get(AuthorityNames.ROLE_TELLER));

        Employee teller3 = new Employee(
                "bank_teller3", "teller3@bank.com", hash,
                AccountStatus.SUSPENDED, 1);
        teller3.addAuthority(a.get(AuthorityNames.ROLE_TELLER));

        employeeRepository.saveAll(List.of(firstAdmin, secondAdmin, manager, teller1, teller2, teller3));
    }

    private void seedCustomers() {
        Customer sharma = new Customer("Mr. Sharma", "sharma@example.com", KycStatus.OVERDUE);
        Customer iyer   = new Customer("Ms. Iyer",   "iyer@example.com",   KycStatus.VERIFIED);
        Customer khan   = new Customer("Mr. Khan",   "khan@example.com",   KycStatus.OVERDUE);

        customerRepository.saveAll(Set.of(sharma, iyer, khan));
    }
}
