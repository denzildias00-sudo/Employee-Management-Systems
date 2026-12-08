package com.example.employee.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDTO addEmployee(@Valid @RequestBody EmployeeDTO dto) {
        return service.addEmployee(dto);
    }

    @GetMapping
    public List<EmployeeDTO> getAllEmployees() {
        return service.getAllEmployees();
    }

    @GetMapping("/{empNo}")
    public EmployeeDTO getEmployeeById(@PathVariable Long empNo) {
        return service.getEmployeeById(empNo);
    }

    @PutMapping("/{empNo}")
    public EmployeeDTO updateEmployee(@PathVariable Long empNo,
                                      @Valid @RequestBody EmployeeDTO dto) {
        return service.updateEmployee(empNo, dto);
    }

    @DeleteMapping("/{empNo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Long empNo) {
        service.deleteEmployee(empNo);
    }

    @GetMapping("/reports/prefix")
    public List<EmployeeDTO> prefixReport(@RequestParam String letter) {
        return service.searchByPrefix(letter);
    }

    @GetMapping("/reports/experience")
    public List<EmployeeDTO> experienceReport(@RequestParam int years) {
        return service.searchByExperience(years);
    }

    @GetMapping("/reports/salary")
    public List<EmployeeDTO> salaryReport(@RequestParam BigDecimal minSalary) {
        return service.searchBySalary(minSalary);
    }
}
