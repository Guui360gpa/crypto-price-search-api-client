// Espelha os DTOs do backend (camelCase)

export type ProblemDetail = {
  title?: string
  status?: number
  detail?: string
  errors?: Record<string, string>
}

export type AuthResponse = { token: string }

export type User = {
  id: number
  email: string
  createdAt: string
}

export type Order =
  | 'MARKET_CAP_DESC'
  | 'MARKET_CAP_ASC'
  | 'VOLUME_DESC'
  | 'VOLUME_ASC'
  | 'ID_ASC'
  | 'ID_DESC'

export type MarketCoin = {
  id: string
  symbol: string
  name: string
  image: string | null
  currentPrice: number | null
  marketCap: number | null
  marketCapRank: number | null
  totalVolume: number | null
  high24h: number | null
  low24h: number | null
  priceChangePercentage24h: number | null
}

// Slice do Spring Data: sem total de paginas, so sabe se ha proxima
export type Slice<T> = {
  content: T[]
  number: number
  size: number
  first: boolean
  last: boolean
  numberOfElements: number
}

export type PriceResponse = { coinId: string; currency: string; price: number }

export type SearchCoin = {
  id: string
  name: string
  symbol: string
  marketCapRank: number | null
  thumb: string | null
  large: string | null
}

export type CoinDetails = {
  id: string
  symbol: string
  name: string
  marketCapRank: number | null
  marketData: {
    currentPrice: Record<string, number>
    marketCap: Record<string, number>
    priceChange24h: number | null
    priceChangePercentage24h: number | null
  } | null
}

// Cada ponto: [timestamp em ms, valor]
export type MarketChart = {
  prices: [number, number][]
  marketCaps: [number, number][]
  totalVolumes: [number, number][]
}

export type TrendingCoin = {
  id: string
  name: string
  symbol: string
  marketCapRank: number | null
  thumb: string | null
  large: string | null
  score: number
  priceUsd: number | null
  priceChangePercentage24h: Record<string, number> | null
}

export type Sentiment = 'extreme_fear' | 'fear' | 'neutral' | 'greed' | 'extreme_greed'

export type GlobalMarket = {
  activeCryptocurrencies: number
  markets: number
  totalMarketCap: Record<string, number>
  totalVolume: Record<string, number>
  marketCapPercentage: Record<string, number>
  marketCapChangePercentage24hUsd: number | null
  volumeChangePercentage24hUsd: number | null
  updatedAt: number
  fearAndGreedIndex: { value: number; sentiment: Sentiment } | null
}

export type ExchangeRate = {
  name: string
  unit: string
  value: number
  type: 'crypto' | 'fiat' | 'commodity'
}

export type ExchangeRates = { rates: Record<string, ExchangeRate> }
