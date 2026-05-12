const API_BASE =
  typeof window !== "undefined"
    ? ""
    : process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { "Content-Type": "application/json", ...options?.headers },
    ...options,
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || `Request failed: ${res.status}`);
  }
  if (res.status === 204) return undefined as T;
  return res.json();
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

// --- Employees ---
export interface Employee {
  id: string;
  fullName: string;
  email: string;
  position: string;
  department: string;
  phone: string;
  awsAccountId?: string;
  status: "ACTIVE" | "INACTIVE" | "ON_LEAVE";
  createdAt?: string;
}

export const employees = {
  list: (params = "") =>
    request<PageResponse<Employee>>(`/api/v1/employees?size=100&${params}`),
  get: (id: string) => request<Employee>(`/api/v1/employees/${id}`),
  create: (data: Partial<Employee>) =>
    request<Employee>("/api/v1/employees", {
      method: "POST",
      body: JSON.stringify(data),
    }),
  update: (id: string, data: Partial<Employee>) =>
    request<Employee>(`/api/v1/employees/${id}`, {
      method: "PUT",
      body: JSON.stringify(data),
    }),
  deactivate: (id: string) =>
    request<void>(`/api/v1/employees/${id}/deactivate`, { method: "PATCH" }),
  activate: (id: string) =>
    request<void>(`/api/v1/employees/${id}/activate`, { method: "PATCH" }),
};

// --- Squads ---
export interface SquadMembership {
  id: string;
  employeeId: string;
  role: "LEADER" | "MEMBER";
  joinedAt: string;
}

export interface Squad {
  id: string;
  name: string;
  description: string;
  department: string;
  leaderId?: string;
  status: "ACTIVE" | "INACTIVE";
  activeMemberCount: number;
  members: SquadMembership[];
  createdAt?: string;
}

export const squads = {
  list: (params = "") =>
    request<PageResponse<Squad>>(`/api/v1/squads?size=100&${params}`),
  get: (id: string) => request<Squad>(`/api/v1/squads/${id}`),
  create: (data: Partial<Squad>) =>
    request<Squad>("/api/v1/squads", {
      method: "POST",
      body: JSON.stringify(data),
    }),
  addMember: (squadId: string, data: { employeeId: string; role: string }) =>
    request<Squad>(`/api/v1/squads/${squadId}/members`, {
      method: "POST",
      body: JSON.stringify(data),
    }),
  removeMember: (squadId: string, employeeId: string) =>
    request<void>(`/api/v1/squads/${squadId}/members/${employeeId}`, {
      method: "DELETE",
    }),
};

// --- Certifications ---
export interface Certification {
  id: string;
  name: string;
  code: string;
  level: "FOUNDATIONAL" | "ASSOCIATE" | "PROFESSIONAL" | "SPECIALTY";
  description: string;
  examCost: number;
  validityYears: number;
  prerequisites?: string;
  active: boolean;
  createdAt?: string;
}

export interface CertificationEvidence {
  id: string;
  evidenceType: string;
  fileUrl?: string;
  externalUrl?: string;
  fileName?: string;
  description?: string;
  createdAt?: string;
}

export interface EmployeeCertification {
  id: string;
  employeeId: string;
  certification: Certification;
  obtainedAt: string;
  expiresAt: string;
  credentialNumber?: string;
  score?: number;
  status: "ACTIVE" | "EXPIRING_SOON" | "EXPIRED";
  evidences: CertificationEvidence[];
  createdAt?: string;
}

export const certifications = {
  list: (params = "") =>
    request<PageResponse<Certification>>(
      `/api/v1/certifications?size=100&${params}`
    ),
  create: (data: Partial<Certification>) =>
    request<Certification>("/api/v1/certifications", {
      method: "POST",
      body: JSON.stringify(data),
    }),
};

export const employeeCertifications = {
  list: (params = "") =>
    request<PageResponse<EmployeeCertification>>(
      `/api/v1/employee-certifications?size=100&${params}`
    ),
  byEmployee: (employeeId: string) =>
    request<EmployeeCertification[]>(
      `/api/v1/employee-certifications/employee/${employeeId}`
    ),
  register: (data: {
    employeeId: string;
    certificationId: string;
    obtainedAt: string;
    credentialNumber?: string;
    score?: number;
  }) =>
    request<EmployeeCertification>("/api/v1/employee-certifications", {
      method: "POST",
      body: JSON.stringify(data),
    }),
  expiring: (days = 90) =>
    request<EmployeeCertification[]>(
      `/api/v1/employee-certifications/expiring?days=${days}`
    ),
};

// --- Study Plans ---
export interface StudyGoal {
  id: string;
  title: string;
  description?: string;
  resourceUrl?: string;
  resourceType?: string;
  dueDate?: string;
  status: "PENDING" | "IN_PROGRESS" | "COMPLETED";
  progressPercentage: number;
  orderIndex: number;
}

export interface StudyPlan {
  id: string;
  title: string;
  description?: string;
  employeeId: string;
  certificationId: string;
  mentorId?: string;
  startDate?: string;
  targetExamDate?: string;
  status: "DRAFT" | "IN_PROGRESS" | "COMPLETED" | "CANCELLED";
  progressPercentage: number;
  goals: StudyGoal[];
  createdAt?: string;
}

export const studyPlans = {
  list: (params = "") =>
    request<PageResponse<StudyPlan>>(
      `/api/v1/study-plans?size=100&${params}`
    ),
};

// --- Vouchers ---
export interface Voucher {
  id: string;
  code: string;
  voucherType: "FULL_DISCOUNT" | "PARTIAL_DISCOUNT" | "FREE_RETAKE";
  certificationId?: string;
  value?: number;
  discountPercentage?: number;
  expiresAt: string;
  source?: string;
  status: "AVAILABLE" | "RESERVED" | "USED" | "EXPIRED";
  assignedTo?: string;
  assignedAt?: string;
  usedAt?: string;
  createdAt?: string;
}

export const vouchers = {
  list: (params = "") =>
    request<PageResponse<Voucher>>(`/api/v1/vouchers?size=100&${params}`),
};
