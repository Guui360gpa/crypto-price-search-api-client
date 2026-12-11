import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { Change } from '@/components/Change'
import { CoinAvatar } from '@/components/CoinAvatar'
import { ErrorState } from '@/components/ErrorState'
import { PageHeader } from '@/components/Page'
import { Skeleton } from '@/components/ui/skeleton'
import { useTrending } from '@/hooks/queries'
import { useFormat } from '@/lib/format'

export function TrendingPage() {
  const { t } = useTranslation()
  const { money } = useFormat()
  const trending = useTrending()

  return (
    <>
      <PageHeader title={t('trending.title')} description={t('trending.subtitle')} />
      {trending.error ? (
        <ErrorState error={trending.error} onRetry={() => trending.refetch()} />
      ) : (
        <ol className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
          {trending.isPending
            ? Array.from({ length: 9 }, (_, i) => <Skeleton key={i} className="h-28 rounded-xl" />)
            : trending.data.coins.map((coin) => (
                <li key={coin.id}>
                  <Link
                    to={`/coins/${coin.id}`}
                    className="flex h-full items-center gap-4 rounded-xl border border-border bg-card p-4 outline-none transition-colors hover:border-primary/50 focus-visible:ring-2 focus-visible:ring-ring"
                  >
                    <span className="num w-7 font-heading text-2xl text-brass" aria-label={t('trending.position', { position: coin.score + 1 })}>
                      {coin.score + 1}
                    </span>
                    <CoinAvatar src={coin.large ?? coin.thumb} symbol={coin.symbol} className="size-10" />
                    <div className="min-w-0 flex-1">
                      <p className="truncate font-medium">{coin.name}</p>
                      <p className="text-xs text-muted-foreground">
                        <span className="uppercase">{coin.symbol}</span>
                        {' · '}
                        {coin.marketCapRank ? `#${coin.marketCapRank}` : t('trending.rankUnknown')}
                      </p>
                    </div>
                    <div className="text-right">
                      <p className="num text-sm" title={t('trending.priceUsd')}>{money(coin.priceUsd, 'usd')}</p>
                      <Change value={coin.priceChangePercentage24h?.usd} className="text-xs" />
                    </div>
                  </Link>
                </li>
              ))}
        </ol>
      )}
    </>
  )
}
