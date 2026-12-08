export const ROLES = {
  ADMIN: 'ROLE_ADMIN',
  DOCTOR: 'ROLE_DOCTOR',
  PATIENT: 'ROLE_PATIENT',
  RECEPTIONIST: 'ROLE_RECEPTIONIST',
};

export const ROLE_LABELS = {
  [ROLES.ADMIN]: 'Quản trị viên',
  [ROLES.DOCTOR]: 'Bác sĩ',
  [ROLES.PATIENT]: 'Bệnh nhân',
  [ROLES.RECEPTIONIST]: 'Lễ tân',
};

export const ROLE_DEFAULT_DASHBOARD = {
  [ROLES.ADMIN]: '/admin/dashboard',
  [ROLES.DOCTOR]: '/doctor/dashboard',
  [ROLES.RECEPTIONIST]: '/receptionist/dashboard',
  [ROLES.PATIENT]: '/patient/dashboard',
};

export function getDefaultDashboardPath(roles = []) {
  if (roles.includes(ROLES.ADMIN)) return ROLE_DEFAULT_DASHBOARD[ROLES.ADMIN];
  if (roles.includes(ROLES.DOCTOR)) return ROLE_DEFAULT_DASHBOARD[ROLES.DOCTOR];
  if (roles.includes(ROLES.RECEPTIONIST)) return ROLE_DEFAULT_DASHBOARD[ROLES.RECEPTIONIST];
  if (roles.includes(ROLES.PATIENT)) return ROLE_DEFAULT_DASHBOARD[ROLES.PATIENT];
  return '/';
}
