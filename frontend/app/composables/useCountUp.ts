import { usePreferredReducedMotion } from '@vueuse/core'

export function useCountUp(target: Ref<number>, durationMs = 1200) {
  const value = ref(0)
  const reduced = usePreferredReducedMotion()
  let frame = 0

  function run(to: number) {
    cancelAnimationFrame(frame)
    if (import.meta.server || reduced.value === 'reduce') { value.value = to; return }
    const from = value.value
    const start = performance.now()
    const step = (now: number) => {
      const t = Math.min(1, (now - start) / durationMs)
      value.value = Math.round(from + (to - from) * (1 - (1 - t) ** 3))
      if (t < 1) frame = requestAnimationFrame(step)
    }
    frame = requestAnimationFrame(step)
  }

  onMounted(() => run(target.value))
  watch(target, run)
  onBeforeUnmount(() => cancelAnimationFrame(frame))
  return value
}
