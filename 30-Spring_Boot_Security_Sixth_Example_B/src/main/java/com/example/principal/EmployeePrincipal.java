package com.example.principal;

import com.example.model.AccountStatus;
import com.example.model.Employee;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

public class EmployeePrincipal implements UserDetails, CredentialsContainer, Serializable {

	private static final long serialVersionUID = 1L;
	private final Long id;
    private final String email;
    private transient String password;
    private final AccountStatus accountStatus;
    private final Set<GrantedAuthority> authorities;

    private EmployeePrincipal(Long id, String email, String password, AccountStatus accountStatus, Set<GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.accountStatus = accountStatus;
        this.authorities = authorities;
    }

    public static EmployeePrincipal from(Employee employee) {
        Set<GrantedAuthority> granted = employee.getAuthorities().stream()
                .map(a -> (GrantedAuthority) new SimpleGrantedAuthority(a.getName()))
                .collect(Collectors.toUnmodifiableSet());

        return new EmployeePrincipal(
                employee.getId(),
                employee.getEmail(),
                employee.getPassword(),
                employee.getAccountStatus(),
                granted
        );
    }

    public Long getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return accountStatus != AccountStatus.EXPIRED;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountStatus != AccountStatus.SUSPENDED;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
    
    @Override
    public void eraseCredentials() {
        this.password = null;
    }
}
