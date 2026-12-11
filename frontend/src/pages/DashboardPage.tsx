import type { ReactNode } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { Change } from '@/components/Change'
import { CoinTable } from '@/components/CoinTable'
import { DominanceDonut } from '@/components/charts/DominanceDonut'
import { FearGreedLoupe } from '@/components/charts/FearGreedLoupe'
import { HistoryChart } from '@/components/charts/HistoryChart'
import { ErrorState } from '@/components/ErrorState'
import { PageHeader, Panel } from '@/components/Page'
import { TrendingList } from '@/components/TrendingList'
import { Skeleton } from '@/components/ui/skeleton'
import { useGlobal, useMarketChart, useMarkets, useTrending } from '@/hooks/queries'
import { useFormat } from '@/lib/format'
import { usePreferences } from '@/lib/preferences'

function Stat({ label, value, detail, loading }: { label: string; value: ReactNode; detail?: ReactNode; loading: boolean }) {
  return (
    <div className="rounded-xl border border-border bg-card px-5 py-4">
      <p className="text-sm text-muted-foreground">{label}</p>
      {loading ? (
        <Skeleton className="mt-2 h-8 w-32" />
      ) : (
        <p className="num mt-1 font-heading text-3xl font-medium tracking-tight">{value}</p>
      )}
      <div className="mt-1 min-h-5 text-xs text-muted-foreground">{!loading && detail}</div>
    </div>
  )
}

function SeeAll({ to, children }: { to: string; children: ReactNode }) {
  return (
    <Link to={to} className="shrink-0 text-sm text-primary underline-offset-4 hover:underline">
      {children}
    </Link>
  )
}

export function DashboardPage() {
  const { t } = useTranslation()
  const { money, number, percent, date } = useFormat()
  const { currency } = usePreferences()

  const global = useGlobal()
  const markets = useMarkets(currency, 'MARKET_CAP_DESC', 0, 10)
  const trending = useTrending()
  const btc = useMarketChart('bitcoin', currency, { kind: 'days', days: 30 })

  const g = global.data
  // O endpoint global traz valores em varias moedas; se faltar a escolhida, usa USD
  const quote = g && g.totalMarketCap[currency] !== undefined ? currency : 'usd'

  return (
    <>
      <PageHeader
        title={t('dashboard.title')}
        description={g ? t('dashboard.updatedAt', { time: date(g.updatedAt * 1000, { dateStyle: 'short', timeStyle: 'short' }) }) : undefined}
      />

      {global.error ? (
        <ErrorState error={global.error} onRetry={() => global.refetch()} className="mb-6" />
      ) : (
        <div className="mb-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          <Stat
            label={t('dashboard.totalMarketCap')}
            loading={global.isPending}
            value={g && money(g.totalMarketCap[quote], quote, { compact: true })}
            detail={g && <span className="inline-flex gap-1"><Change value={g.marketCapChangePercentage24hUsd} /></span>}
          />
          <Stat
            label={t('dashboard.totalVolume')}
            loading={global.isPending}
            value={g && money(g.totalVolume[quote], quote, { compact: true })}
            detail={g && <Change value={g.volumeChangePercentage24hUsd} />}
          />
          <Stat
            label={t('dashboard.btcDominance')}
            loading={global.isPending}
            value={g && percent(g.marketCapPercentage.btc)}
          />
          <Stat
            label={t('dashboard.activeCoins')}
            loading={global.isPending}
            value={g && number(g.activeCryptocurrencies)}
            detail={g && t('dashboard.exchanges', { value: number(g.markets) })}
          />
        </div>
      )}

      <div className="grid gap-4 lg:grid-cols-3">
        <Panel
          title={t('dashboard.btcChart')}
          className="lg:col-span-2"
          action={<SeeAll to="/coins/bitcoin">Bitcoin</SeeAll>}
        >
          {btc.error ? (
            <ErrorState error={btc.error} onRetry={() => btc.refetch()} />
          ) : btc.data ? (
            <HistoryChart points={btc.data.prices} currency={currency} height={280} ariaLabel={t('dashboard.btcChart')} />
          ) : (
            <Skeleton className="h-70 w-full" />
          )}
        </Panel>

        <Panel title={t('dashboard.fearGreed')} description={t('dashboard.fearGreedHelp')}>
          {global.isPending ? (
            <Skeleton className="mx-auto aspect-square w-full max-w-56 rounded-full" />
          ) : g?.fearAndGreedIndex ? (
            <FearGreedLoupe value={g.fearAndGreedIndex.value} sentiment={g.fearAndGreedIndex.sentiment} />
          ) : (
            <p className="text-sm text-muted-foreground">—</p>
          )}
        </Panel>

        <Panel
          title={t('dashboard.topCoins')}
          className="lg:col-span-2"
          bodyClassName="px-3 pb-3 pt-2"
          action={<SeeAll to="/markets">{t('dashboard.seeAllMarkets')}</SeeAll>}
        >
          {markets.error ? (
            <ErrorState error={markets.error} onRetry={() => markets.refetch()} />
          ) : (
            <CoinTable coins={markets.data?.content} currency={currency} loading={markets.isPending} compact />
          )}
        </Panel>

        <div className="flex flex-col gap-4">
          <Panel title={t('dashboard.dominance')} description={t('dashboard.dominanceHelp')}>
            {g ? <DominanceDonut shares={g.marketCapPercentage} /> : global.isPending ? <Skeleton className="h-44 w-full" /> : null}
          </Panel>
          <Panel
            title={t('dashboard.trendingNow')}
            bodyClassName="pt-2"
            action={<SeeAll to="/trending">{t('dashboard.seeAllTrending')}</SeeAll>}
          >
            {trending.error ? (
              <ErrorState error={trending.error} onRetry={() => trending.refetch()} />
            ) : trending.data ? (
              <TrendingList coins={trending.data.coins.slice(0, 6)} />
            ) : (
              <Skeleton className="h-60 w-full" />
            )}
          </Panel>
        </div>
      </div>
    </>
  )
}
