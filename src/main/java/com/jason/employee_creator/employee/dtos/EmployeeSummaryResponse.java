package com.jason.employee_creator.employee.dtos;

import com.jason.employee_creator.employee.entities.Employee;

/** Basic directory info only: what any colleague is allowed to see. */
public final class EmployeeSummaryResponse extends EmployeeResponse {

  private EmployeeSummaryResponse(Employee employee) {
    super(employee);
  }

  public static EmployeeSummaryResponse of(Employee employee) {
    return new EmployeeSummaryResponse(employee);
  }
}
