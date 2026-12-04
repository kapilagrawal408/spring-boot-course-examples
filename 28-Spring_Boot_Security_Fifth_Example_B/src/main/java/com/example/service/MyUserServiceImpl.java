package com.example.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.dto.MyUserRegistrationRequest;
import com.example.dto.MyUserResponse;
import com.example.exception.PasswordMismatchException;
import com.example.exception.UserAlreadyExistsException;
import com.example.model.MyUser;
import com.example.principal.MyUserPrincipal;
import com.example.repository.MyUserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class MyUserServiceImpl implements MyUserService {

	/**
	 * Role constants live here so callers never have to spell out the string
	 * literal
	 */
	private static final String ROLE_TEMP_USER = "ROLE_TEMP_USER";
	private static final String ROLE_PERM_USER = "ROLE_PERM_USER";

	private final MyUserRepository repository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		MyUser user = repository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("No user found for email: " + email));

		return new MyUserPrincipal(user.getId(), user.getEmail(), user.getName(), user.getRole(), user.getPassword());
	}

	@Override
	@Transactional
	public MyUserResponse registerUser(MyUserRegistrationRequest request) {

		if (repository.existsByEmail(request.email())) {
			throw new UserAlreadyExistsException(request.email());
		}

		if (!request.password().equals(request.confirmPassword())) {
			throw new PasswordMismatchException("Password and confirm password do not match");
		}

		/*
		 * Role is hard-coded here. The client cannot influence it 
		 * this is the whole point of the register → approve → login workflow.
		 */
		MyUser user = new MyUser(request.email(), passwordEncoder.encode(request.password()), request.name(), ROLE_TEMP_USER);
		return toResponse(repository.save(user));
	}

	@Override
	@Transactional
	public void approveUser(Long id) {
		MyUser user = repository.findById(id)
				.orElseThrow(() -> new UsernameNotFoundException("No user found with id: " + id));

		if (!ROLE_TEMP_USER.equals(user.getRole())) {
			throw new IllegalStateException(
					"User with id " + id + " is not pending approval (current role: " + user.getRole() + ")");
		}

		user.setRole(ROLE_PERM_USER);
	}

	@Override
	public List<MyUserResponse> listPendingUsers() {
		return repository.findPendingUsers().stream().map(this::toResponse).toList();
	}

	@Override
	public MyUserResponse getProfileByEmail(String email) {
		MyUser user = repository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("No user found for email: " + email));
		return toResponse(user);
	}

	/**
	 * Maps the entity to the response DTO. Kept private to this service because the
	 * mapping is trivial and local. If other services ever need it, promote this to
	 * a dedicated MyUserMapper class.
	 */
	private MyUserResponse toResponse(MyUser user) {
		return new MyUserResponse(user.getId(), user.getEmail(), user.getName(), user.getRole());
	}
}