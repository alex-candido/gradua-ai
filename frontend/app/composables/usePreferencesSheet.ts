import { storeToRefs } from 'pinia'

const WEEKS_PER_TERM = 16
const TYPICAL_COURSE_HOURS = 64
const HOURS_MIN = 256
const HOURS_MAX = 512
const HOURS_STEP = 32

export function usePreferencesSheet(open: Ref<boolean>) {
  const store = usePlanStore()
  const { detail, curriculum } = storeToRefs(store)
  const track = ref('')
  const hours = ref(384)
  const courses = ref('')
  const saving = ref(false)
  const failed = ref(false)

  // Abre sempre com o que está salvo; fechar sem salvar descarta.
  watch(open, (isOpen) => {
    if (!isOpen || !detail.value) return
    track.value = detail.value.track ?? ''
    hours.value = Math.min(HOURS_MAX, Math.max(HOURS_MIN, detail.value.maxHours ?? 384))
    courses.value = detail.value.maxCourses ? String(detail.value.maxCourses) : ''
    failed.value = false
  })

  const tracks = computed(() => curriculum.value?.tracks ?? [])
  const weekly = computed(() => Math.round(hours.value / WEEKS_PER_TERM))
  const maxFitting = computed(() => Math.floor(hours.value / TYPICAL_COURSE_HOURS))
  const courseOptions = computed(() => [3, 4, 5, 6, 7, 8].map(n => ({ value: String(n), label: `até ${n} cadeiras`, fits: n <= maxFitting.value })))
  watch(maxFitting, (max) => { if (courses.value && Number(courses.value) > max) courses.value = '' })

  const changed = computed(() => !!detail.value && (
    (detail.value.track ?? '') !== track.value
    || (detail.value.maxHours ?? 384) !== hours.value
    || (detail.value.maxCourses ? String(detail.value.maxCourses) : '') !== courses.value))

  async function save() {
    saving.value = true
    failed.value = false
    try {
      await store.savePreferences({ track: track.value || null, maxHours: hours.value, maxCourses: courses.value ? Number(courses.value) : null })
      open.value = false
    }
    catch {
      failed.value = true
    }
    finally {
      saving.value = false
    }
  }

  return { track, hours, courses, tracks, weekly, maxFitting, courseOptions, changed, saving, failed, save, typical: TYPICAL_COURSE_HOURS, limits: { min: HOURS_MIN, max: HOURS_MAX, step: HOURS_STEP } }
}
