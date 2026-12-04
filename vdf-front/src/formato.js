const numero = new Intl.NumberFormat('pt-BR')
const decimal = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 })

export const fmtNum = (v) => (v == null ? '–' : numero.format(v))
export const fmtDec = (v) => (v == null ? '–' : decimal.format(v))
export const fmtPct = (v) => (v == null ? '–' : `${decimal.format(v)}%`)

const doisDigitos = (n) => String(n).padStart(2, '0')

export function fmtHora(iso) {
  if (!iso) return '–'
  const d = new Date(iso)
  return `${doisDigitos(d.getHours())}:${doisDigitos(d.getMinutes())}`
}

export function fmtDataHora(iso) {
  if (!iso) return '–'
  const d = new Date(iso)
  return `${doisDigitos(d.getDate())}/${doisDigitos(d.getMonth() + 1)} ${fmtHora(iso)}`
}

export function fmtData(isoData) {
  if (!isoData) return '–'
  const [, mes, dia] = isoData.split('-')
  return `${dia}/${mes}`
}

// 75 -> "1:15", 4000 -> "1h 06min", 200000 -> "2d 7h"
export function fmtDuracao(segundos) {
  if (segundos == null || Number.isNaN(segundos)) return '–'
  const s = Math.max(0, Math.floor(segundos))
  const dias = Math.floor(s / 86400)
  const horas = Math.floor((s % 86400) / 3600)
  const minutos = Math.floor((s % 3600) / 60)
  if (dias) return `${dias}d ${horas}h`
  if (horas) return `${horas}h ${doisDigitos(minutos)}min`
  return `${minutos}:${doisDigitos(s % 60)}`
}

// Minutos (com casas decimais) -> duração
export const fmtMinutos = (min) => (min == null ? '–' : fmtDuracao(min * 60))

export const segundosDesde = (iso, agora = Date.now()) => (agora - new Date(iso).getTime()) / 1000

export const iniciais = (nome = '') =>
  nome.split(' ').filter(Boolean).slice(0, 2).map((p) => p[0]).join('').toUpperCase()
