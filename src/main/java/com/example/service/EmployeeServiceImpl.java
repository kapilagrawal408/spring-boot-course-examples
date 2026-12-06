package com.example.service;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.dto.EmployeeResponse;
import com.example.exception.AuthorityNotFoundException;
//import com.example.exception.EmailAlreadyInUseException;
import com.example.exception.EmployeeNotFoundException;
import com.example.exception.InvalidAccountStatusTransitionException;
import com.example.exception.InvalidAuthorityOperationException;
import com.example.model.AccountStatus;
import com.example.model.Authority;
import com.example.model.Employee;
import com.example.principal.EmployeePrincipal;
import com.example.repository.AuthorityRepository;
import com.example.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

	 private static final Set<AccountStatus> TOGGLEABLE_STATUSES =
	         EnumSet.of(AccountStatus.ACTIVE, AccountStatus.SUSPENDED);
	
	 private final EmployeeRepository employeeRepository;
	 private final AuthorityRepository authorityRepository;
	
	 // ------------------------------------------------------------------
	 // UserDetailsService
	 // ------------------------------------------------------------------
	
	 @Override
	 @Transactional(readOnly = true)
	 public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
	     Employee employee = employeeRepository.findByEmailWithAuthorities(email)
	             .orElseThrow(() -> new UsernameNotFoundException(
	                     "No employee with email: " + email));
	
	     return EmployeePrincipal.from(employee);
	 }
	
	 // ------------------------------------------------------------------
	 // Read operations
	 // ------------------------------------------------------------------
	
	 @Override
	 @Transactional(readOnly = true)
	 public EmployeeResponse viewEmployeeById(Long employeeId) {
	     Employee employee = employeeRepository.findById(employeeId)
	             .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
	     return EmployeeResponse.from(employee);
	 }
	
	 @Override
	 @Transactional(readOnly = true)
	 public List<EmployeeResponse> viewEmployees() {
	     return employeeRepository.findAllWithAuthorities().stream()
	             .map(EmployeeResponse::from)
	             .toList();
	 }
	 
	 // ------------------------------------------------------------------
	 // Grant / revoke
	 // ------------------------------------------------------------------
	
	 @Override
	 public EmployeeResponse grantAuthority(Long employeeId, String authorityName) {
	     Employee employee = employeeRepository.findById(employeeId)
	             .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
	
	     Authority authority = authorityRepository.findByName(authorityName)
	             .orElseThrow(() -> new AuthorityNotFoundException(authorityName));
	
	     assertPermissionAuthority(authority);
	
	     // Accessing the lazy collection inside the transaction initializes it.
		 // HashSet.add returns false if the element was already present.
		 boolean added = employee.getAuthorities().add(authority);
		 if (!added) {
		     throw new InvalidAuthorityOperationException(InvalidAuthorityOperationException.Reason.ALREADY_HAS, "Employee " + employeeId + " already has authority " + authorityName);
		 }
		
		 // No explicit save needed: employee is managed, dirty checking
		 // will insert the join row on flush.
	     return EmployeeResponse.from(employee);
	 }
	
	 @Override
	 public EmployeeResponse revokeAuthority(Long employeeId, String authorityName) {
	     Employee employee = employeeRepository.findById(employeeId)
	             .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
	
	     Authority authority = authorityRepository.findByName(authorityName)
	             .orElseThrow(() -> new AuthorityNotFoundException(authorityName));
	
	     assertPermissionAuthority(authority);
	
	     // Authority equality is by id, so remove works even though the
		 // instance in the collection may differ from the one we just fetched.
		 boolean removed = employee.getAuthorities().remove(authority);
		 if (!removed) {
		     throw new InvalidAuthorityOperationException(InvalidAuthorityOperationException.Reason.DOES_NOT_HAVE, "Employee " + employeeId + " does not have authority " + authorityName);
	     }
		
	     return EmployeeResponse.from(employee);
	 }
	
	 // ------------------------------------------------------------------
	 // Account status transitions
	 // ------------------------------------------------------------------
	
	 @Override
	 public EmployeeResponse setExpired(Long employeeId) {
	     Employee employee = employeeRepository.findById(employeeId)
	             .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
	
	     if (employee.getAccountStatus() == AccountStatus.EXPIRED) {
	         throw new InvalidAccountStatusTransitionException("Employee " + employeeId + " is already EXPIRED");
	     }
	
	     employee.setAccountStatus(AccountStatus.EXPIRED);
	     return EmployeeResponse.from(employee);
	 }
	
	 @Override
	 public EmployeeResponse changeAccountStatus(Long employeeId, AccountStatus targetStatus) {
	     if (targetStatus == null || !TOGGLEABLE_STATUSES.contains(targetStatus))
	         throw new InvalidAccountStatusTransitionException("Only ACTIVE and SUSPENDED are allowed via this operation.");
	
	 Employee employee = employeeRepository.findById(employeeId)
	         .orElseThrow(() -> new EmployeeNotFoundException(employeeId));
	
	 AccountStatus current = employee.getAccountStatus();
	
	 if (current == AccountStatus.EXPIRED)
	     throw new InvalidAccountStatusTransitionException("Employee " + employeeId + " is EXPIRED and cannot be restored");
	
	 if (current == targetStatus) 
	     throw new InvalidAccountStatusTransitionException("Employee " + employeeId + " is already " + targetStatus);
	
	     employee.setAccountStatus(targetStatus);
	     return EmployeeResponse.from(employee);
	 }
	
	 // ------------------------------------------------------------------
	 // helpers
	 // ------------------------------------------------------------------
	
	 private void assertPermissionAuthority(Authority authority) {
	     if (authority.getName().startsWith("ROLE_")) {
		    	 throw new InvalidAuthorityOperationException(
				 InvalidAuthorityOperationException.Reason.ROLE_NOT_GRANTABLE,
		         "Role authorities cannot be granted or revoked"
			 );
	     }
	 }
}
