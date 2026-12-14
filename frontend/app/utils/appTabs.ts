import { CalendarDays, GraduationCap } from '@lucide/vue'

// As abas são do curso aberto; sem curso (o /app sem id), as duas levam ao /app.
export function appTabs(id?: string) {
  const base = id ? `/app/${id}` : '/app'
  return [
    { to: base, label: 'Meu curso', icon: GraduationCap },
    { to: id ? `${base}/week` : base, label: 'Minha semana', icon: CalendarDays },
  ]
}
