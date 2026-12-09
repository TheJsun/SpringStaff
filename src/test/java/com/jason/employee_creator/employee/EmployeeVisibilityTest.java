package com.jason.employee_creator.employee;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;

import com.jason.employee_creator.department.entities.Department;
import com.jason.employee_creator.employee.entities.Employee;
import com.jason.employee_creator.support.ApiIntegrationTest;
import com.jason.employee_creator.user.Role;
import io.restassured.response.ValidatableResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

public class EmployeeVisibilityTest extends ApiIntegrationTest {

  private static final List<String> PRIVATE_FIELDS = List.of(
    "address",
    "contractType",
    "startDate",
    "finishDate",
    "onGoing",
    "employmentType",
    "hoursPerWeek"
  );

  private Employee self;
  private Employee colleague;

  @BeforeEach
  public void seedEmployees() {
    Department department = createDepartment("Engineering");
    self = persistEmployee("Self", "self@example.com");
    colleague = persistEmployee("Colleague", "colleague@example.com");
    self.setDepartment(department);
    colleague.setDepartment(department);
    employeeRepository.saveAndFlush(self);
    employeeRepository.saveAndFlush(colleague);
  }

  private String selfSession() {
    createUser("self.login@example.com", Role.EMPLOYEE, self);
    return login("self.login@example.com", PASSWORD);
  }

  private ValidatableResponse getEmployee(String session, Long id) {
    return given()
      .cookie(SESSION_COOKIE, session)
      .when()
      .get("/api/employees/" + id)
      .then()
      .statusCode(HttpStatus.OK.value());
  }

  private void assertHasBasicFields(ValidatableResponse response) {
    response
      .body("$", hasKey("id"))
      .body("$", hasKey("firstName"))
      .body("$", hasKey("lastName"))
      .body("$", hasKey("email"))
      .body("$", hasKey("phoneNumber"))
      .body("$", hasKey("jobRole"))
      .body("department.name", equalTo("Engineering"));
  }

  @Test
  public void getById_employeeViewingColleague_returnsBasicFieldsOnly() {
    ValidatableResponse response = getEmployee(
      selfSession(),
      colleague.getId()
    );

    assertHasBasicFields(response);
    for (String field : PRIVATE_FIELDS) {
      response.body("$", not(hasKey(field)));
    }
  }

  @Test
  public void getById_employeeViewingSelf_returnsFullDetails() {
    ValidatableResponse response = getEmployee(selfSession(), self.getId());

    assertHasBasicFields(response);
    for (String field : PRIVATE_FIELDS) {
      response.body("$", hasKey(field));
    }
    response.body("address", equalTo("1 Test Street, Melbourne VIC 3000"));
  }

  @Test
  public void getById_admin_returnsFullDetails() {
    ValidatableResponse response = getEmployee(
      adminSession(),
      colleague.getId()
    );

    assertHasBasicFields(response);
    for (String field : PRIVATE_FIELDS) {
      response.body("$", hasKey(field));
    }
  }

  @Test
  public void getAll_employee_hidesPrivateFieldsOfColleagues() {
    String session = selfSession();
    ValidatableResponse response = given()
      .cookie(SESSION_COOKIE, session)
      .when()
      .get("/api/employees")
      .then()
      .statusCode(HttpStatus.OK.value())
      .body("$", hasSize(2));

    String colleagueRow = "find { it.id == " + colleague.getId() + " }";
    response.body(colleagueRow + ".email", equalTo("colleague@example.com"));
    for (String field : PRIVATE_FIELDS) {
      response.body(colleagueRow, not(hasKey(field)));
    }
  }

  @Test
  public void getAll_admin_includesPrivateFieldsForEveryone() {
    ValidatableResponse response = given()
      .cookie(SESSION_COOKIE, adminSession())
      .when()
      .get("/api/employees")
      .then()
      .statusCode(HttpStatus.OK.value())
      .body("$", hasSize(2));

    for (String field : PRIVATE_FIELDS) {
      response.body("every { it.containsKey('" + field + "') }", equalTo(true));
    }
  }
}
