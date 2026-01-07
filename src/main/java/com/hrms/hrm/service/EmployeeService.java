package com.hrms.hrm.service;


import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrms.hrm.entity.Employee;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.enums.Role;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public List<Employee> getEmployeesByCompany(Long companyId) {
        return employeeRepository.findByCompanyId(companyId);
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    public Employee getEmployeeByEmployeeId(String employeeId) {
        return employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + employeeId));
    }

    @Transactional
    public Employee createEmployee(Employee employee, String email, String password) {
        // Check if employee ID already exists
        if (employeeRepository.existsByEmployeeId(employee.getEmployeeId())) {
            throw new RuntimeException("Employee ID already exists");
        }

        // Create user account
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(employee.getUser().getFullName());
        user.setPhoneNumber(employee.getUser().getPhoneNumber());
        user.setRole(Role.EMPLOYEE);
        user.setCompany(employee.getCompany());
        user = userRepository.save(user);

        employee.setUser(user);
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Long id, Employee employeeDetails) {
        Employee employee = getEmployeeById(id);

        employee.setDesignation(employeeDetails.getDesignation());
        employee.setDepartment(employeeDetails.getDepartment());
        employee.setManager(employeeDetails.getManager());
        employee.setDateOfBirth(employeeDetails.getDateOfBirth());
        employee.setGender(employeeDetails.getGender());
        employee.setAddress(employeeDetails.getAddress());
        employee.setEmergencyContact(employeeDetails.getEmergencyContact());
        employee.setEmergencyContactName(employeeDetails.getEmergencyContactName());
        employee.setBasicSalary(employeeDetails.getBasicSalary());
        employee.setBankName(employeeDetails.getBankName());
        employee.setBankAccountNumber(employeeDetails.getBankAccountNumber());
        employee.setEpfNumber(employeeDetails.getEpfNumber());
        employee.setEtfNumber(employeeDetails.getEtfNumber());

        return employeeRepository.save(employee);
    }

    public void deleteEmployee(Long id) {
        Employee employee = getEmployeeById(id);
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    public long getEmployeeCountByCompany(Long companyId) {
        return employeeRepository.countByCompanyId(companyId);
    }
}
