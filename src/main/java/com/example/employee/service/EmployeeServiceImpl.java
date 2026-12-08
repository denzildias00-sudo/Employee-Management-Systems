package com.example.employee.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.entity.Employee;
import com.example.employee.exception.ResourceNotFoundException;
import com.example.employee.repository.EmployeeRepository;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    private EmployeeDTO toDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmpNo(employee.getEmpNo());
        dto.setEmpName(employee.getEmpName());
        dto.setDoj(employee.getDoj());
        dto.setGender(employee.getGender());
        dto.setBsalary(employee.getBsalary());
        return dto;
    }

    private Employee toEntity(EmployeeDTO dto) {
        Employee employee = new Employee();
        copyFields(dto, employee);
        return employee;
    }

    private void copyFields(EmployeeDTO dto, Employee employee) {
        employee.setEmpName(dto.getEmpName());
        employee.setDoj(dto.getDoj());
        employee.setGender(dto.getGender());
        employee.setBsalary(dto.getBsalary());
    }

    private Employee findEmployee(Long empNo) {
        return repository.findById(empNo)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Employee not found with ID: " + empNo));
    }

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO dto) {
        return toDTO(repository.save(toEntity(dto)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long empNo) {
        return toDTO(findEmployee(empNo));
    }

    @Override
    public EmployeeDTO updateEmployee(Long empNo, EmployeeDTO dto) {
        Employee employee = findEmployee(empNo);
        copyFields(dto, employee);
        return toDTO(repository.save(employee));
    }

    @Override
    public void deleteEmployee(Long empNo) {
        repository.delete(findEmployee(empNo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> searchByPrefix(String letter) {
        if (letter == null || letter.isBlank()) {
            throw new IllegalArgumentException("Letter must not be blank");
        }
        return repository.findByEmpNameStartingWithIgnoreCase(letter.trim())
            .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> searchByExperience(int years) {
        if (years < 0) {
            throw new IllegalArgumentException("Years cannot be negative");
        }
        LocalDate cutoffDate = LocalDate.now().minusYears(years);
        return repository.findByDojBefore(cutoffDate)
            .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> searchBySalary(BigDecimal minSalary) {
        if (minSalary == null || minSalary.signum() <= 0) {
            throw new IllegalArgumentException("Minimum salary must be greater than zero");
        }
        return repository.findByBsalaryGreaterThanEqual(minSalary)
            .stream().map(this::toDTO).toList();
    }
}
