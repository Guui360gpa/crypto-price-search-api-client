import i18n from '@/i18n'
import { getToken, setToken } from '@/lib/session'
import type {
  AuthResponse,
  CoinDetails,
  ExchangeRates,
  GlobalMarket,
  MarketChart,
  MarketCoin,
  Order,
  PriceResponse,
  ProblemDetail,
  SearchCoin,
  Slice,
  TrendingCoin,
  User,
} from '@/types/api'

const BASE_URL = import.meta.env.VITE_API_URL ?? '/api'

export class ApiError extends Error {
  readonly status: number
  readonly problem: ProblemDetail | null

  constructor(status: number, problem: ProblemDetail | null) {
    super(problem?.detail ?? `HTTP ${status}`)
    this.status = status
    this.problem = problem
  }
}

type RequestOptions = {
  method?: 'GET' | 'POST'
  body?: unknown
  params?: Record<string, string | number | undefined>
  auth?: boolean
}

async function request<T>(path: string, { method = 'GET', body, params, auth = true }: RequestOptions = {}): Promise<T> {
  const url = new URL(BASE_URL + path, window.location.origin)
  Object.entries(params ?? {}).forEach(([key, value]) => {
    if (value !== undefined && value !== '') url.searchParams.set(key, String(value))
  })

  const headers: Record<string, string> = {
    Accept: 'application/json, application/problem+json',
    // As mensagens de validacao do backend seguem o idioma do site
    'Accept-Language': i18n.language === 'en' ? 'en' : 'pt-BR',
  }
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  const token = getToken()
  if (auth && token) headers.Authorization = `Bearer ${token}`

  let response: Response
  try {
    response = await fetch(url, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) })
  } catch {
    // Sem resposta: API fora do ar ou sem rede
    throw new ApiError(0, null)
  }

  if (!response.ok) {
    let problem: ProblemDetail | null = null
    try {
      problem = (await response.json()) as ProblemDetail
    } catch {
      problem = null
    }
    // Token expirado ou conta removida: encerra a sessao
    if (response.status === 401 && auth && token) setToken(null)
    throw new ApiError(response.status, problem)
  }

  if (response.status === 201 || response.status === 204) return undefined as T
  return (await response.json()) as T
}

export const api = {
  register: (email: string, password: string) =>
    request<void>('/auth/register', { method: 'POST', body: { email, password }, auth: false }),
  login: (email: string, password: string) =>
    request<AuthResponse>('/auth/login', { method: 'POST', body: { email, password }, auth: false }),
  me: () => request<User>('/users/me'),

  price: (coinId: string, currency: string) =>
    request<PriceResponse>(`/crypto/prices/coin/${encodeURIComponent(coinId)}`, { params: { currency } }),
  markets: (currency: string, order: Order, page: number, size: number) =>
    request<Slice<MarketCoin>>('/crypto/prices/markets', { params: { currency, order, page, size } }),
  search: (query: string) =>
    request<{ coins: SearchCoin[] }>('/crypto/prices/search', { params: { query } }),
  details: (coinId: string) =>
    request<CoinDetails>(`/crypto/prices/coin/details/${encodeURIComponent(coinId)}`),
  marketChart: (coinId: string, currency: string, days: number) =>
    request<MarketChart>(`/crypto/prices/${encodeURIComponent(coinId)}/market-chart`, { params: { currency, days } }),
  marketChartRange: (coinId: string, currency: string, from: number, to: number) =>
    request<MarketChart>(`/crypto/prices/${encodeURIComponent(coinId)}/market-chart/range`, {
      params: { currency, from, to },
    }),
  trending: () => request<{ coins: TrendingCoin[] }>('/crypto/prices/trending'),
  global: () => request<GlobalMarket>('/crypto/prices/global'),
  exchangeRates: () => request<ExchangeRates>('/crypto/prices/exchange-rates'),
}
