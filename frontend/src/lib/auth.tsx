import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import { useTranslation } from 'react-i18next'
import { toast } from 'sonner'
import { api } from '@/lib/api'
import { getToken, isTokenUsable, onTokenChange, setToken, tokenExpiresAt } from '@/lib/session'

type AuthContextValue = {
  isAuthenticated: boolean
  login: (email: string, password: string) => Promise<void>
  register: (email: string, password: string) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient()
  const { t } = useTranslation()
  const manualLogout = useRef(false)
  const [token, setTokenState] = useState<string | null>(() => {
    const stored = getToken()
    if (isTokenUsable(stored)) return stored
    setToken(null)
    return null
  })

  // Reage a logout vindo de qualquer lugar (ex.: um 401 no cliente HTTP)
  useEffect(() => onTokenChange((next) => {
    setTokenState(next)
    if (next) return
    queryClient.clear()
    toast(manualLogout.current ? t('auth.loggedOut') : t('auth.sessionExpired'))
    manualLogout.current = false
  }), [queryClient, t])

  // Encerra a sessao quando o token expira, mesmo sem nova requisicao
  useEffect(() => {
    if (!token) return
    const expiresAt = tokenExpiresAt(token)
    if (expiresAt === null) return
    const timer = window.setTimeout(() => setToken(null), Math.max(expiresAt - Date.now(), 0))
    return () => window.clearTimeout(timer)
  }, [token])

  const login = useCallback(async (email: string, password: string) => {
    const response = await api.login(email, password)
    setToken(response.token)
  }, [])

  const register = useCallback(async (email: string, password: string) => {
    await api.register(email, password)
    await login(email, password)
  }, [login])

  const logout = useCallback(() => {
    manualLogout.current = true
    setToken(null)
  }, [])

  const value = useMemo(
    () => ({ isAuthenticated: token !== null, login, register, logout }),
    [token, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}
