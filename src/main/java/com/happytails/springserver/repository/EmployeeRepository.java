package com.happytails.springserver.repository;

import com.happytails.springserver.models.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @Query(value = "SELECT DISTINCT city FROM employee ORDER BY city",
           nativeQuery = true)
    List<String> getAllCities();
}