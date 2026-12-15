import { storeToRefs } from 'pinia'

type Confirm = 'rename' | 'discard' | 'adopt' | null

// E se? no Meu curso (spec C1, seções 4 e 5): menu dos cenários, modo cenário e as ações com confirmação.
export function useScenario() {
  const store = usePlanStore()
  const { detail, main, scenarios, isScenario } = storeToRefs(store)
  const busy = ref(false)
  const error = ref('')
  const confirm = ref<Confirm>(null)
  const name = ref('')

  const graduation = computed(() => detail.value?.plan.graduation ?? null)
  const mainGraduation = computed(() => (isScenario.value ? main.value : detail.value)?.plan.graduation ?? null)

  // Onde cada cadeira que mudou estava no principal, para a marca "mudou".
  const moved = computed(() => {
    if (!isScenario.value || !main.value || !detail.value) return new Map<string, string>()
    const changes = movedComponents(main.value.plan.terms, detail.value.plan.terms)
    return new Map([...changes].map(([code, m]) => [code, m.from ?? 'fora do plano']))
  })
  const movedOf = (code: string) => moved.value.get(code) ?? ''

  async function run(action: () => Promise<string | null | undefined | void>) {
    busy.value = true
    error.value = ''
    try {
      const next = await action()
      confirm.value = null
      if (typeof next === 'string') await navigateTo(`/app/${next}`)
    }
    catch (e) {
      error.value = errorMessage(e)
    }
    finally {
      busy.value = false
    }
  }

  function ask(kind: Exclude<Confirm, null>) {
    error.value = ''
    name.value = detail.value?.name ?? ''
    confirm.value = kind
  }

  return {
    isScenario, scenarios, detail, graduation, mainGraduation, movedOf, busy, error, confirm, name, ask,
    select: (id: string) => navigateTo(`/app/${id}`),
    create: () => run(() => store.createScenario()),
    rename: () => run(async () => {
      if (!name.value.trim()) throw { data: { detail: 'Dê um nome ao cenário' } }
      await store.renameScenario(name.value.trim())
    }),
    discard: () => run(() => store.discardScenario()),
    // O id não muda ao adotar: recarrega o mesmo plano, agora principal.
    adopt: () => run(async () => {
      const id = await store.adoptScenario()
      if (id) await store.open(id)
    }),
  }
}
