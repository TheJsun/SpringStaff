package com.jason.employee_creator.employee.dtos;

public record CreateEmployeeResponse(
  EmployeeDetailResponse employee,
  String temporaryPassword
) {
  public static CreateEmployeeResponse of(CreateEmployeeResult result) {
    return new CreateEmployeeResponse(
      EmployeeDetailResponse.of(result.employee()),
      result.temporaryPassword()
    );
  }
}
