package com.example.employee.service;

import java.math.BigDecimal;
import java.util.List;

import com.example.employee.dto.EmployeeDTO;

public interface EmployeeService {
    EmployeeDTO addEmployee(EmployeeDTO dto);
    List<EmployeeDTO> getAllEmployees();
    EmployeeDTO getEmployeeById(Long empNo);
    EmployeeDTO updateEmployee(Long empNo, EmployeeDTO dto);
    void deleteEmployee(Long empNo);
    List<EmployeeDTO> searchByPrefix(String letter);
    List<EmployeeDTO> searchByExperience(int years);
    List<EmployeeDTO> searchBySalary(BigDecimal minSalary);
}
