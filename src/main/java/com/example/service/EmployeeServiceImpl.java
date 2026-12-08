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
import com.example.exception.ResourceAccessDeniedException;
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
	 public EmployeeResponse grantAuthority(Long callerId, Long employeeId, String authorityName) {

	     Employee caller = employeeRepository.findById(callerId)
	             .orElseThrow(() -> new EmployeeNotFoundException(callerId));

	     Employee target = employeeRepository.findById(employeeId)
	             .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

	     Authority authority = authorityRepository.findByName(authorityName)
	             .orElseThrow(() -> new AuthorityNotFoundException(authorityName));

	     assertCanManage(caller, target, "grant authorities to");
	     assertPermissionAuthority(authority);

	     boolean added = target.getAuthorities().add(authority);
	     if (!added) {
	         throw new InvalidAuthorityOperationException(
	                 InvalidAuthorityOperationException.Reason.ALREADY_HAS,
	                 "This employee already has the authority '" + authorityName
	                 + "', so there is nothing to grant.");
	     }

	     return EmployeeResponse.from(target);
	 }
	
	 @Override
	 public EmployeeResponse revokeAuthority(Long callerId, Long employeeId, String authorityName) {
		    Employee caller = employeeRepository.findById(callerId)
		            .orElseThrow(() -> new EmployeeNotFoundException(callerId));

		    Employee target = employeeRepository.findById(employeeId)
		            .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

		    Authority authority = authorityRepository.findByName(authorityName)
		            .orElseThrow(() -> new AuthorityNotFoundException(authorityName));

		    assertCanManage(caller, target, "revoke authorities from");
		    assertPermissionAuthority(authority);
	
	     // Authority equality is by id, so remove works even though the
		 // instance in the collection may differ from the one we just fetched.
		 boolean removed = target.getAuthorities().remove(authority);
		 if (!removed) {
		     throw new InvalidAuthorityOperationException(InvalidAuthorityOperationException.Reason.DOES_NOT_HAVE, "Employee " + employeeId + " does not have authority " + authorityName);
	     }
		
	     return EmployeeResponse.from(target);
	 }
	
	 // ------------------------------------------------------------------
	 // Account status transitions
	 // ------------------------------------------------------------------
	
	 @Override
	 public EmployeeResponse setExpired(Long callerId, Long employeeId) {
		    Employee caller = employeeRepository.findById(callerId)
		            .orElseThrow(() -> new EmployeeNotFoundException(callerId));

		    Employee target = employeeRepository.findById(employeeId)
		            .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

		    assertCanManage(caller, target, "expire");
	
	     if (target.getAccountStatus() == AccountStatus.EXPIRED) {
	         throw new InvalidAccountStatusTransitionException("Employee " + employeeId + " is already EXPIRED");
	     }
	
	     target.setAccountStatus(AccountStatus.EXPIRED);
	     return EmployeeResponse.from(target);
	 }
	
	 @Override
	 public EmployeeResponse changeAccountStatus(Long callerId, Long employeeId,
	                                             AccountStatus targetStatus) {

	     if (targetStatus == null) {
	         throw new IllegalArgumentException(
	                 "The target status is required and must be either ACTIVE or SUSPENDED.");
	     }
	     if (targetStatus == AccountStatus.EXPIRED) {
	         throw new InvalidAccountStatusTransitionException(
	                 "Use the expire endpoint to mark an account as EXPIRED. This endpoint "
	                 + "only toggles between ACTIVE and SUSPENDED.");
	     }

	     Employee caller = employeeRepository.findById(callerId)
	             .orElseThrow(() -> new EmployeeNotFoundException(callerId));

	     Employee target = employeeRepository.findById(employeeId)
	             .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

	     assertCanManage(caller, target, "change the status of");

	     AccountStatus current = target.getAccountStatus();

	     if (current == AccountStatus.EXPIRED) {
	         throw new InvalidAccountStatusTransitionException(
	                 "This employee's account has already expired and cannot be restored.");
	     }
	     if (current == targetStatus) {
	         throw new InvalidAccountStatusTransitionException(
	                 "This employee's account is already " + targetStatus + ".");
	     }

	     target.setAccountStatus(targetStatus);
	     return EmployeeResponse.from(target);
	 }
	
	 // ------------------------------------------------------------------
	 // helpers
	 // ------------------------------------------------------------------
	
	 private void assertCanManage(Employee caller, Employee target, String verbPhrase) {
		    if (caller.getId().equals(target.getId())) {
		        throw new ResourceAccessDeniedException(
		                "You cannot " + verbPhrase + " your own account.");
		    }
		
		    if (caller.getHierarchyLevel() <= target.getHierarchyLevel()) {
		        throw new ResourceAccessDeniedException(
		                "You cannot " 
		        + verbPhrase + " an account at the same or higher level than your own.");
		    }
	 }
	 
	 //you can't change the role
	 private void assertPermissionAuthority(Authority authority) {
	     if (authority.getName().startsWith("ROLE_")) {
		    	 throw new InvalidAuthorityOperationException(
				 InvalidAuthorityOperationException.Reason.ROLE_NOT_GRANTABLE,
		         "Role authorities cannot be granted or revoked"
			 );
	     }
	 }
}
