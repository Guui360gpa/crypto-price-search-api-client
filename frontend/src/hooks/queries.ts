import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { api } from '@/lib/api'
import type { Order } from '@/types/api'

// O plano Demo da CoinGecko permite 100 chamadas/min: os dados ficam em cache
// por um tempo e nao sao buscados de novo ao trocar de pagina.
const MINUTE = 60_000

export const useMe = (enabled: boolean) =>
  useQuery({ queryKey: ['me'], queryFn: api.me, enabled, staleTime: 5 * MINUTE })

export const useGlobal = () =>
  useQuery({ queryKey: ['global'], queryFn: api.global, staleTime: 2 * MINUTE })

export const useTrending = () =>
  useQuery({ queryKey: ['trending'], queryFn: api.trending, staleTime: 5 * MINUTE })

export const useExchangeRates = () =>
  useQuery({ queryKey: ['exchange-rates'], queryFn: api.exchangeRates, staleTime: 5 * MINUTE })

export const useMarkets = (currency: string, order: Order, page: number, size: number) =>
  useQuery({
    queryKey: ['markets', currency, order, page, size],
    queryFn: () => api.markets(currency, order, page, size),
    staleTime: MINUTE,
    placeholderData: keepPreviousData,
  })

export const useSearch = (query: string) =>
  useQuery({
    queryKey: ['search', query],
    queryFn: () => api.search(query),
    enabled: query.length >= 2,
    staleTime: 10 * MINUTE,
  })

export const useCoinDetails = (coinId: string) =>
  useQuery({ queryKey: ['details', coinId], queryFn: () => api.details(coinId), staleTime: MINUTE })

export const usePrice = (coinId: string, currency: string) =>
  useQuery({ queryKey: ['price', coinId, currency], queryFn: () => api.price(coinId, currency), staleTime: MINUTE })

export type ChartWindow = { kind: 'days'; days: number } | { kind: 'range'; from: number; to: number }

export const useMarketChart = (coinId: string, currency: string, window: ChartWindow) =>
  useQuery({
    queryKey: ['chart', coinId, currency, window],
    queryFn: () =>
      window.kind === 'days'
        ? api.marketChart(coinId, currency, window.days)
        : api.marketChartRange(coinId, currency, window.from, window.to),
    staleTime: 5 * MINUTE,
    placeholderData: keepPreviousData,
  })
