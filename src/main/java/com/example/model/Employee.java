package com.example.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employees")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
//@ToString(of = {"id", "name", "email", "accountStatus", "hierarchyLevel"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, length = 255, unique = true)
    private String email;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 20)
    private AccountStatus accountStatus;

    // display/order metadata only, not used in security decisions
    @Column(name = "hierarchy_level", nullable = false)
    private Integer hierarchyLevel;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
    		name = "employee_authorities",
    		joinColumns = @JoinColumn(
    			name = "employee_id",
    			nullable = false 
    		),
    		inverseJoinColumns = @JoinColumn(
			name = "authority_id",
			nullable = false
    		),
    		uniqueConstraints = @UniqueConstraint(
    				name = "uk_employee_authorities",
    	            columnNames = {"employee_id", "authority_id"}
	    )
	)
    @Setter(AccessLevel.NONE)
    private Set<Authority> authorities = new HashSet<>();
    

    public Employee(String name,
                    String email,
                    String password,
                    AccountStatus accountStatus,
                    Integer hierarchyLevel) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.accountStatus = accountStatus;
        this.hierarchyLevel = hierarchyLevel;
    }
    
    public void addAuthority(Authority authority) {
        this.authorities.add(authority);
    }

    public void removeAuthority(Authority authority) {
        this.authorities.remove(authority);
    }
}
