import { useEventListener, useResizeObserver } from '@vueuse/core'

export function useTimelineScroll() {
  const track = ref<HTMLElement | null>(null)
  const canBack = ref(false)
  const canForward = ref(false)

  function update() {
    const el = track.value
    if (!el) return
    canBack.value = el.scrollLeft > 4
    canForward.value = el.scrollLeft + el.clientWidth < el.scrollWidth - 4
  }

  function scroll(direction: 1 | -1) {
    const el = track.value
    if (el) el.scrollBy({ left: direction * el.clientWidth * 0.8 })
  }

  useEventListener(track, 'scroll', update, { passive: true })
  useResizeObserver(track, update)
  onMounted(() => nextTick(update))
  return { track, canBack, canForward, scroll, update }
}
