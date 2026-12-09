export function useAction() {
  const busy = ref(false)
  const error = ref('')
  const notice = ref('')

  async function run(action: () => Promise<unknown>, done?: string | (() => void)) {
    busy.value = true
    error.value = ''
    notice.value = ''
    try {
      await action()
      if (typeof done === 'string') notice.value = done
      else done?.()
      return true
    } catch (e) {
      error.value = errorMessage(e)
      return false
    } finally {
      busy.value = false
    }
  }

  function reset() {
    error.value = ''
    notice.value = ''
  }

  return { busy, error, notice, run, reset }
}
