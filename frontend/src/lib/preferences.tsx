import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { useTranslation } from 'react-i18next'

export type Theme = 'dark' | 'light'

export const QUOTE_CURRENCIES = ['brl', 'usd', 'eur', 'gbp', 'jpy', 'btc', 'eth'] as const

const THEME_KEY = 'tokenloupe.theme'
const CURRENCY_KEY = 'tokenloupe.currency'

type PreferencesValue = {
  theme: Theme
  setTheme: (theme: Theme) => void
  currency: string
  setCurrency: (currency: string) => void
}

const PreferencesContext = createContext<PreferencesValue | null>(null)

export function PreferencesProvider({ children }: { children: ReactNode }) {
  const { i18n } = useTranslation()
  const [theme, setThemeState] = useState<Theme>(() =>
    localStorage.getItem(THEME_KEY) === 'light' ? 'light' : 'dark',
  )
  // Sem escolha salva, a moeda acompanha o idioma: BRL em portugues, USD em ingles
  const [storedCurrency, setStoredCurrency] = useState<string | null>(() => localStorage.getItem(CURRENCY_KEY))
  const currency = storedCurrency ?? (i18n.language === 'en' ? 'usd' : 'brl')

  useEffect(() => {
    document.documentElement.classList.toggle('dark', theme === 'dark')
  }, [theme])

  const setTheme = useCallback((next: Theme) => {
    localStorage.setItem(THEME_KEY, next)
    setThemeState(next)
  }, [])

  const setCurrency = useCallback((next: string) => {
    localStorage.setItem(CURRENCY_KEY, next)
    setStoredCurrency(next)
  }, [])

  const value = useMemo(() => ({ theme, setTheme, currency, setCurrency }), [theme, setTheme, currency, setCurrency])

  return <PreferencesContext.Provider value={value}>{children}</PreferencesContext.Provider>
}

export function usePreferences() {
  const context = useContext(PreferencesContext)
  if (!context) throw new Error('usePreferences must be used inside PreferencesProvider')
  return context
}
