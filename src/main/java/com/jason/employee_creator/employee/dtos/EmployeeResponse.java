package com.jason.employee_creator.employee.dtos;

import com.jason.employee_creator.department.dtos.DepartmentResponse;
import com.jason.employee_creator.employee.entities.Employee;
import com.jason.employee_creator.user.CurrentUser;
import java.util.List;

public abstract class EmployeeResponse {

  private final Long id;
  private final String firstName;
  private final String lastName;
  private final String middleName;
  private final String email;
  private final String phoneNumber;
  private final String jobRole;
  private final DepartmentResponse department;

  protected EmployeeResponse(Employee employee) {
    this.id = employee.getId();
    this.firstName = employee.getFirstName();
    this.lastName = employee.getLastName();
    this.middleName = employee.getMiddleName();
    this.email = employee.getEmail();
    this.phoneNumber = employee.getPhoneNumber();
    this.jobRole = employee.getJobRole();
    this.department =
      employee.getDepartment() != null
        ? DepartmentResponse.of(employee.getDepartment())
        : null;
  }

  public static EmployeeResponse forViewer(
    Employee employee,
    CurrentUser viewer
  ) {
    return canSeeDetails(employee, viewer)
      ? EmployeeDetailResponse.of(employee)
      : EmployeeSummaryResponse.of(employee);
  }

  public static List<EmployeeResponse> forViewer(
    List<Employee> employees,
    CurrentUser viewer
  ) {
    return employees
      .stream()
      .map(e -> forViewer(e, viewer))
      .toList();
  }

  private static boolean canSeeDetails(Employee employee, CurrentUser viewer) {
    if (viewer == null) {
      return false;
    }
    return (
      viewer.isAdmin() ||
      (viewer.getEmployeeId() != null &&
        viewer.getEmployeeId().equals(employee.getId()))
    );
  }

  public Long getId() {
    return id;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public String getMiddleName() {
    return middleName;
  }

  public String getEmail() {
    return email;
  }

  public String getPhoneNumber() {
    return phoneNumber;
  }

  public String getJobRole() {
    return jobRole;
  }

  public DepartmentResponse getDepartment() {
    return department;
  }
}
