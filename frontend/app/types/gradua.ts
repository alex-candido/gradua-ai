import type { components } from './api'

type Schemas = components['schemas']

export type InstitutionSummary = Schemas['InstitutionSummary']
export type InstitutionDetail = Schemas['InstitutionDetail']
export type CampusCourses = Schemas['CampusCourses']
export type CourseCard = Schemas['CourseCard']
export type CurriculumRef = Schemas['CurriculumRef']
export type CurriculumDetail = Schemas['CurriculumDetail']
export type CurriculumItem = Schemas['CurriculumItem']
export type TrackView = Schemas['TrackView']
export type TranscriptCheck = Schemas['TranscriptCheck']
export type ProgressBar = Schemas['ProgressBar']
export type ComponentView = Schemas['ComponentView']
export type PlanView = Schemas['PlanView']
export type PlanTerm = Schemas['PlanTerm']
export type Completed = Schemas['Completed']
export type Adjustment = Schemas['Adjustment']
export type PlanSummary = Schemas['PlanSummaryResponse']
export type PlanDetail = Schemas['PlanDetailResponse']
export type ScenarioSummary = Schemas['ScenarioSummaryResponse']
export type TermResultsResponse = Schemas['TermResultsResponse']
export type Week = Schemas['WeekResponse']
export type WeekCourse = Schemas['WeekCourse']
export type WeekClash = Schemas['WeekClash']
export type PlanAdjustment = Schemas['AdjustmentResponse']

export interface CatalogItem { code: string, name: string, hours: number, label: string, inTrack: boolean }

export type StudentQuery = Record<string, string | string[]>

export interface PlanOptionsQuery {
  track?: string
  hours?: string
  courses?: string
  skip?: string[]
  add?: string[]
}

export interface Me {
  id: string
  name: string
  email: string
  emailVerified: boolean
  hasPassword: boolean
  loginMethods: string[]
  roles: string[]
  authorities: string[]
  consentRequired: boolean
  // Conta arquivada: quando será apagada de vez; nulo em conta ativa.
  deletesAt: string | null
}

export interface CatalogVersion { version: string, importedAt: string, courses: number, components: number }
export interface Page<T> { content: T[], page: number, size: number, totalElements: number, totalPages: number }
export interface AdminDashboard { users: number, students: number, admins: number, courses: number, catalog: CatalogVersion | null }
export interface AdminUser {
  publicId: string, name: string, email: string, enabled: boolean, emailVerified: boolean, roles: string[]
  createdAt: string, lastLoginAt: string | null
}
export interface DataImport {
  id: number, version: string, importedAt: string, status: 'PROCESSING' | 'COMPLETED' | 'FAILED'
  message: string | null, courses: number, components: number
}
export interface AdminCourse {
  slug: string, name: string, institution: string, campus: string, removedAt: string | null
  curricula: { code: string, current: boolean, removedAt: string | null }[]
}
export interface AdminCatalog { version: CatalogVersion | null, removedComponents: number, courses: AdminCourse[] }
export interface AcademicTerm { id: number, institution: string, code: string, startsOn: string, endsOn: string }
export interface AuditEntry {
  id: number, userEmail: string, action: string, target: string | null
  details: Record<string, unknown> | null, createdAt: string
}

declare module '#app' {
  interface PageMeta { superuser?: boolean }
}
