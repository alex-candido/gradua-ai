// Indicador simples: só orienta, quem decide o mínimo é a API (8 caracteres).
export function passwordStrength(password: string) {
  if (password.length < 8) return { score: password ? 1 : 0, label: 'Pelo menos 8 caracteres' }
  const kinds = [/[a-z]/, /[A-Z]/, /\d/, /[^A-Za-z0-9]/].filter(r => r.test(password)).length
  if (password.length >= 12 && kinds >= 3) return { score: 3, label: 'Senha forte' }
  if (password.length >= 10 || kinds >= 3) return { score: 2, label: 'Senha razoável' }
  return { score: 1, label: 'Senha fraca' }
}
