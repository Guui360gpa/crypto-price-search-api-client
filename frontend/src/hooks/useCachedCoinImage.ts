import { useQueryClient } from '@tanstack/react-query'
import type { MarketCoin, SearchCoin, Slice, TrendingCoin } from '@/types/api'

// O endpoint de detalhes nao traz o logo. Reaproveita o que ja veio de
// mercados, busca ou em alta, sem gastar outra chamada a CoinGecko.
export function useCachedCoinImage(coinId: string): string | null {
  const queryClient = useQueryClient()

  for (const [, data] of queryClient.getQueriesData<Slice<MarketCoin>>({ queryKey: ['markets'] })) {
    const coin = data?.content.find((c) => c.id === coinId)
    if (coin?.image) return coin.image
  }
  for (const key of [['search'], ['trending']]) {
    for (const [, data] of queryClient.getQueriesData<{ coins: (SearchCoin | TrendingCoin)[] }>({ queryKey: key })) {
      const coin = data?.coins.find((c) => c.id === coinId)
      if (coin?.large ?? coin?.thumb) return coin.large ?? coin.thumb
    }
  }
  return null
}
