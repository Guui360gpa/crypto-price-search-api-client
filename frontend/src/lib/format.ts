import { useTranslation } from 'react-i18next'
import { useMemo } from 'react'

// Codigos ISO 4217 que o Intl formata como moeda. "btc", "eth" etc. nao sao ISO.
function isIsoCurrency(code: string) {
  try {
    new Intl.NumberFormat('en', { style: 'currency', currency: code })
    return code.length === 3 && !['btc', 'eth', 'xau', 'xag'].includes(code.toLowerCase())
  } catch {
    return false
  }
}

function fractionDigitsFor(value: number) {
  const abs = Math.abs(value)
  if (abs === 0) return 2
  if (abs >= 1) return 2
  if (abs >= 0.01) return 4
  // Memecoins: mostra digitos significativos suficientes
  return Math.min(Math.max(2, -Math.floor(Math.log10(abs)) + 3), 12)
}

export function useFormat() {
  const { i18n } = useTranslation()
  const locale = i18n.language === 'en' ? 'en-US' : 'pt-BR'

  return useMemo(() => {
    const money = (value: number | null | undefined, currency: string, options: { compact?: boolean } = {}) => {
      if (value === null || value === undefined) return '—'
      const digits = options.compact ? 2 : fractionDigitsFor(value)
      const base: Intl.NumberFormatOptions = {
        notation: options.compact ? 'compact' : 'standard',
        maximumFractionDigits: digits,
        minimumFractionDigits: options.compact ? 0 : Math.min(2, digits),
      }
      if (isIsoCurrency(currency)) {
        return new Intl.NumberFormat(locale, { ...base, style: 'currency', currency: currency.toUpperCase() }).format(value)
      }
      return `${new Intl.NumberFormat(locale, base).format(value)} ${currency.toUpperCase()}`
    }

    const number = (value: number | null | undefined, options: Intl.NumberFormatOptions = {}) =>
      value === null || value === undefined ? '—' : new Intl.NumberFormat(locale, options).format(value)

    const percent = (value: number | null | undefined, options: { signed?: boolean } = {}) => {
      if (value === null || value === undefined) return '—'
      return new Intl.NumberFormat(locale, {
        style: 'percent',
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
        signDisplay: options.signed ? 'exceptZero' : 'auto',
      }).format(value / 100)
    }

    const date = (value: number | string | Date, options: Intl.DateTimeFormatOptions = { dateStyle: 'medium' }) =>
      new Intl.DateTimeFormat(locale, options).format(new Date(value))

    return { locale, money, number, percent, date }
  }, [locale])
}
