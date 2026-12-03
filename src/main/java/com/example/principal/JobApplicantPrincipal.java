package com.example.principal;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
public class JobApplicantPrincipal implements UserDetails, CredentialsContainer, Serializable {
	private static final long serialVersionUID = 1L;
	
	private final Integer id;
	private final String name;
	private final String email;
	
	/*
	 * This is best way to avoid serializing password if Principal 
	 * object is serialized before eraseCredential is called still 
	 * password will have value null
	 */ 
	private transient String password; 
	
	@Override
	public void eraseCredentials() {
		password = null;
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Collections.emptyList();
	}
	
	@Override
	public String getUsername() {
		return email;
	}
	
	@Override
	public boolean equals(Object o) {
	    if (this == o) return true;
	    if (!(o instanceof JobApplicantPrincipal other)) return false;
	    return email.equals(other.email);
	}

	@Override
	public int hashCode() {
	    return email.hashCode();
	}
}
