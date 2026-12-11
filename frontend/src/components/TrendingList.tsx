import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { Change } from '@/components/Change'
import { CoinAvatar } from '@/components/CoinAvatar'
import { useFormat } from '@/lib/format'
import type { TrendingCoin } from '@/types/api'

export function TrendingList({ coins }: { coins: TrendingCoin[] }) {
  const { t } = useTranslation()
  const { money } = useFormat()
  return (
    <ol className="divide-y divide-border">
      {coins.map((coin) => (
        <li key={coin.id}>
          <Link
            to={`/coins/${coin.id}`}
            className="flex items-center gap-3 rounded py-2.5 text-sm outline-none hover:text-primary focus-visible:ring-2 focus-visible:ring-ring"
          >
            <span className="num w-4 text-xs text-muted-foreground" aria-label={t('trending.position', { position: coin.score + 1 })}>
              {coin.score + 1}
            </span>
            <CoinAvatar src={coin.thumb} symbol={coin.symbol} className="size-6" />
            <span className="min-w-0 flex-1 truncate font-medium">{coin.name}</span>
            <span className="num hidden text-muted-foreground sm:inline">{money(coin.priceUsd, 'usd')}</span>
            <Change value={coin.priceChangePercentage24h?.usd} className="w-20 justify-end text-xs" />
          </Link>
        </li>
      ))}
    </ol>
  )
}
