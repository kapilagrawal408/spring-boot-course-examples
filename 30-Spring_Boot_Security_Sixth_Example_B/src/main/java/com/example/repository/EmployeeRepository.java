package com.example.repository;

import com.example.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmail(String email);

    // Used on the login path so authorities are loaded inside the same
    // transaction and no LazyInitializationException occurs.
    @Query("select e from Employee e join fetch e.authorities where e.email = :email")
    Optional<Employee> findByEmailWithAuthorities(@Param("email") String email);
    
    //use of distinct is different from distinct in SQL
    //here distinct means if a employee has three permissions then three reference for same employee will not be there
    @Query("select distinct e from Employee e left join fetch e.authorities")
    List<Employee> findAllWithAuthorities();
}