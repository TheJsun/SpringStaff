import { describe, it, expect, vi } from "vitest";
import { screen } from "@testing-library/react";
import EmployeeCard from "./EmployeeCard";
import {
  renderWithProviders,
  makeAuth,
  adminUser,
  employeeUser,
} from "../../test/renderWithProviders";
import { mockEmployee, mockEmployeeSummary } from "../../test/fixtures";
import type { EmployeeResponse } from "../../schemas/employee-schema";

function renderCard(
  user = employeeUser,
  employee: EmployeeResponse = mockEmployee,
) {
  return renderWithProviders(
    <EmployeeCard employee={employee} onDelete={vi.fn()} onEdit={vi.fn()} />,
    { auth: makeAuth({ user }) },
  );
}

describe("EmployeeCard", () => {
  it("renders the employee's full name and role", () => {
    renderCard();
    expect(screen.getByText("Ada Lovelace")).toBeInTheDocument();
    expect(screen.getByText("Engineer")).toBeInTheDocument();
  });

  it("hides the actions menu for non-admins", () => {
    renderCard(employeeUser);
    expect(
      screen.queryByRole("button", { name: "Employee actions" }),
    ).not.toBeInTheDocument();
  });

  it("shows employment and contract columns for admins", () => {
    renderCard(adminUser, mockEmployee);
    expect(screen.getByText("Full-time")).toBeInTheDocument();
    expect(screen.getByText("Permanent")).toBeInTheDocument();
  });

  it("omits private columns for non-admins viewing a summary", () => {
    renderCard(employeeUser, mockEmployeeSummary);
    expect(screen.getByText("Ada Lovelace")).toBeInTheDocument();
    expect(screen.queryByText("Full-time")).not.toBeInTheDocument();
    expect(screen.queryByText("Permanent")).not.toBeInTheDocument();
  });

  it("shows the actions menu for admins", () => {
    renderCard(adminUser);
    expect(
      screen.getByRole("button", { name: "Employee actions" }),
    ).toBeInTheDocument();
  });
});
