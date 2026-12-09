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
}
