import { storeToRefs } from 'pinia'
import type { ScheduleRow } from '~/components/domain/ScheduleInput.vue'
import type { Week } from '~/types/gradua'
import type { ClassSlot } from '~/utils/schedule'

// Quadro de horários da instituição, para o código do SIGAA: um pedido por instituição.
const slotCache = new Map<string, Promise<ClassSlot[]>>()
export function useClassSlots() {
  const { detail } = storeToRefs(usePlanStore())
  const api = useApi()
  const slots = ref<ClassSlot[]>([])
  watch(() => detail.value?.institutionSlug, (slug) => {
    if (!slug) return
    if (!slotCache.has(slug)) {
      slotCache.set(slug, api<{ classSlots?: ClassSlot[] }>(`/api/v1/institutions/${slug}`)
        .then(i => i.classSlots ?? [])
        .catch(() => { slotCache.delete(slug); return [] }))
    }
    slotCache.get(slug)!.then((s) => { slots.value = s })
  }, { immediate: true })
  return slots
}

// Folha do horário de uma cadeira (B2): aulas, professor e o choque com as outras antes de salvar.
export function useScheduleSheet(open: Ref<boolean>, code: Ref<string | null>, week: Ref<Week | null>, onSaved: () => Promise<void>) {
  const api = useApi()
  const route = useRoute()
  const slots = useClassSlots()
  const rows = ref<ScheduleRow[]>([])
  const teacher = ref('')
  const saving = ref<'save' | 'remove' | null>(null)
  const failed = ref(false)

  const course = computed(() => week.value?.courses.find(c => c.code === code.value) ?? null)
  const hasSaved = computed(() => !!course.value?.meetings.length)

  watch(open, (isOpen) => {
    if (!isOpen || !course.value) return
    rows.value = course.value.meetings.map(m => ({ weekday: m.weekday, startsAt: m.startsAt, endsAt: m.endsAt, room: m.room ?? '' }))
    teacher.value = course.value.teacher ?? ''
    failed.value = false
  })

  const valid = computed(() => rows.value.length > 0 && rows.value.every(r => r.startsAt && r.endsAt && r.startsAt < r.endsAt))
  const clashText = computed(() => {
    if (!course.value) return []
    const others = (week.value?.courses ?? []).filter(c => c.code !== code.value)
    return findClashes([{ code: course.value.code, meetings: rows.value }, ...others])
      .filter(c => c.codes.includes(course.value!.code))
      .map((c) => {
        const other = others.find(o => c.codes.includes(o.code))
        return `Choca com ${other?.name ?? 'outra cadeira'} na ${WEEKDAYS[c.weekday - 1]}, ${hourLabel(c.startsAt)}–${hourLabel(c.endsAt)}`
      })
  })

  async function send(meetings: ScheduleRow[], kind: 'save' | 'remove') {
    if (!code.value) return
    saving.value = kind
    failed.value = false
    try {
      await api(`/api/v1/me/plans/${route.params.id}/week/${code.value}`, {
        method: 'PUT',
        body: { meetings: meetings.map(m => ({ ...m, room: m.room.trim() || null })), teacher: kind === 'remove' ? null : teacher.value.trim() || null },
      })
      await onSaved()
      open.value = false
    }
    catch {
      failed.value = true
    }
    finally {
      saving.value = null
    }
  }

  return {
    course, slots, rows, teacher, saving, failed, valid, hasSaved, clashText,
    save: () => send(rows.value, 'save'),
    remove: () => send([], 'remove'),
  }
}
