import {
  isEmployeeDetail,
  type EmployeeResponse,
} from "../../schemas/employee-schema";
import classes from "./EmployeeCard.module.scss";
import { EmployeeAvatar } from "../EmployeeAvatar/EmployeeAvatar";
import { MenuDropdown } from "../MenuDropDown/MenuDropDown";
import { useNavigate } from "react-router-dom";
import { useIsAdmin } from "../../hooks/useIsAdmin";
import {
  formatContractType,
  formatEmploymentType,
  formatStartDate,
  getFullName,
} from "../../services/employee-profile";

interface EmployeeCardProps {
  employee: EmployeeResponse;
  onDelete: (id: number) => void;
  onEdit: (employee: EmployeeResponse) => void;
}

export default function EmployeeCard({
  employee,
  onDelete,
  onEdit,
}: EmployeeCardProps) {
  const navigate = useNavigate();
  const isAdmin = useIsAdmin();
  const detail = isEmployeeDetail(employee) ? employee : null;

  return (
    <article
      className={classes.employeeCard}
      onClick={() => navigate(`/employees/${employee.id}`)}
    >
      <div className={classes.employeeIdentity}>
        <EmployeeAvatar size="sm" employee={employee} />
        <div className={classes.employeeIdentity__text}>
          <p className={classes.employeeIdentity__name}>
            {getFullName(employee)}
          </p>
          <p className={classes.employeeIdentity__role}>{employee.jobRole}</p>
        </div>
      </div>

      <p className={classes.department}>{employee.department?.name ?? "—"}</p>
      {isAdmin && (
        <>
          <p className={classes.type}>
            {detail ? formatEmploymentType(detail.employmentType) : "—"}
          </p>
          <p className={classes.contract}>
            {detail ? formatContractType(detail.contractType) : "—"}
          </p>
          <p className={classes.started}>
            {detail ? formatStartDate(detail.startDate) : "—"}
          </p>
        </>
      )}
      {isAdmin && (
        <MenuDropdown employee={employee} onDelete={onDelete} onEdit={onEdit} />
      )}
    </article>
  );
}
