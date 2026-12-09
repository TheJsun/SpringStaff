import { describe, it, expect, vi } from "vitest";
import { screen } from "@testing-library/react";
import EmployeeDetailsHeader from "./EmployeeDetailsHeader";
import {
  renderWithProviders,
  makeAuth,
  adminUser,
  employeeUser,
} from "../../test/renderWithProviders";
import { mockEmployee, mockEmployeeSummary } from "../../test/fixtures";
import type { EmployeeResponse } from "../../schemas/employee-schema";

function renderHeader(
  user = employeeUser,
  employee: EmployeeResponse = mockEmployee,
) {
  return renderWithProviders(
    <EmployeeDetailsHeader
      employee={employee}
      onEdit={vi.fn()}
      onDelete={vi.fn()}
      isLoading={false}
    />,
    { auth: makeAuth({ user }) },
  );
}

describe("EmployeeDetailsHeader", () => {
  it("renders the employee name and subtitle", () => {
    renderHeader();
    expect(
      screen.getByRole("heading", { name: "Ada Lovelace" }),
    ).toBeInTheDocument();
    expect(screen.getByText(/Engineer/)).toBeInTheDocument();
  });

  it("includes employment and contract in the subtitle for a full profile", () => {
    renderHeader(adminUser, mockEmployee);
    expect(screen.getByText(/Full-time, Permanent/)).toBeInTheDocument();
  });

  it("leaves employment and contract out of the subtitle for a summary", () => {
    renderHeader(employeeUser, mockEmployeeSummary);
    expect(screen.getByText(/Engineer/)).toBeInTheDocument();
    expect(screen.queryByText(/Permanent/)).not.toBeInTheDocument();
  });

  it("shows admin-only actions for admins", () => {
    renderHeader(adminUser);
    expect(
      screen.getByRole("button", { name: "Edit profile" }),
    ).toBeInTheDocument();
  });

  it("hides admin-only actions from non-admins", () => {
    renderHeader(employeeUser);
    expect(
      screen.queryByRole("button", { name: "Edit profile" }),
    ).not.toBeInTheDocument();
  });
});
