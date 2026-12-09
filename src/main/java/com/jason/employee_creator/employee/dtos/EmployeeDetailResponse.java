package com.jason.employee_creator.employee.dtos;

import com.jason.employee_creator.employee.entities.ContractType;
import com.jason.employee_creator.employee.entities.Employee;
import com.jason.employee_creator.employee.entities.EmploymentType;
import java.time.LocalDate;

public final class EmployeeDetailResponse extends EmployeeResponse {

  private final String address;
  private final ContractType contractType;
  private final LocalDate startDate;
  private final LocalDate finishDate;
  private final Boolean onGoing;
  private final EmploymentType employmentType;
  private final Integer hoursPerWeek;

  private EmployeeDetailResponse(Employee employee) {
    super(employee);
    this.address = employee.getAddress();
    this.contractType = employee.getContractType();
    this.startDate = employee.getStartDate();
    this.finishDate = employee.getFinishDate();
    this.onGoing = employee.getOnGoing();
    this.employmentType = employee.getEmploymentType();
    this.hoursPerWeek = employee.getHoursPerWeek();
  }

  public static EmployeeDetailResponse of(Employee employee) {
    return new EmployeeDetailResponse(employee);
  }

  public String getAddress() {
    return address;
  }

  public ContractType getContractType() {
    return contractType;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public LocalDate getFinishDate() {
    return finishDate;
  }

  public Boolean getOnGoing() {
    return onGoing;
  }

  public EmploymentType getEmploymentType() {
    return employmentType;
  }

  public Integer getHoursPerWeek() {
    return hoursPerWeek;
  }
}
