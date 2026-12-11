import { ArrowLeft } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate, useParams } from 'react-router'
import { Change } from '@/components/Change'
import { CoinAvatar } from '@/components/CoinAvatar'
import { HistoryChart } from '@/components/charts/HistoryChart'
import { ErrorState } from '@/components/ErrorState'
import { Panel } from '@/components/Page'
import { CurrencySelect } from '@/components/Preferences'
import { Segmented } from '@/components/Segmented'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Skeleton } from '@/components/ui/skeleton'
import { useCoinDetails, useMarketChart, usePrice, type ChartWindow } from '@/hooks/queries'
import { useCachedCoinImage } from '@/hooks/useCachedCoinImage'
import { ApiError } from '@/lib/api'
import { useFormat } from '@/lib/format'
import { usePreferences } from '@/lib/preferences'
import type { MarketChart } from '@/types/api'

type Metric = keyof MarketChart
type Period = '1' | '7' | '30' | '90' | '365' | 'custom'

const PERIODS: Period[] = ['1', '7', '30', '90', '365', 'custom']
const OTHER_CURRENCIES = ['usd', 'brl', 'eur', 'gbp', 'jpy', 'btc', 'eth']
const DAY = 86_400_000

const toInputDate = (ms: number) => new Date(ms).toISOString().slice(0, 10)

export function CoinPage() {
  const { coinId = '' } = useParams()
  const { t } = useTranslation()
  const navigate = useNavigate()
  const { money } = useFormat()
  const { currency } = usePreferences()
  const image = useCachedCoinImage(coinId)
  // "Hoje" fixado na montagem: limites do seletor de datas
  const [now] = useState(() => Date.now())

  const details = useCoinDetails(coinId)
  const price = usePrice(coinId, currency)

  const [metric, setMetric] = useState<Metric>('prices')
  const [period, setPeriod] = useState<Period>('30')
  const [window, setWindow] = useState<ChartWindow>({ kind: 'days', days: 30 })
  const [from, setFrom] = useState(() => toInputDate(Date.now() - 60 * DAY))
  const [to, setTo] = useState(() => toInputDate(Date.now()))
  const [rangeError, setRangeError] = useState<string | null>(null)

  const chart = useMarketChart(coinId, currency, window)

  const choosePeriod = (next: Period) => {
    setPeriod(next)
    setRangeError(null)
    if (next !== 'custom') setWindow({ kind: 'days', days: Number(next) })
  }

  const applyRange = (event: FormEvent) => {
    event.preventDefault()
    // Datas do formulario em UTC; a API recebe segundos
    const current = Date.now()
    const oldest = current - 365 * DAY + 60_000
    const picked = Date.parse(`${from}T00:00:00Z`)
    if (picked < oldest - DAY) return setRangeError(t('coin.rangeLimit'))
    // A data minima do seletor pode passar de 365 dias por algumas horas (fuso): ajusta
    const fromMs = Math.max(picked, oldest)
    const toMs = Math.min(Date.parse(`${to}T23:59:59Z`), current)
    if (!(fromMs < toMs)) return setRangeError(t('coin.rangeInvalid'))
    setRangeError(null)
    setWindow({ kind: 'range', from: Math.floor(fromMs / 1000), to: Math.floor(toMs / 1000) })
  }

  if (details.error instanceof ApiError && details.error.status === 404) {
    return (
      <div className="mx-auto max-w-md py-16 text-center">
        <h1 className="text-3xl">{t('errors.notFound')}</h1>
        <Button variant="outline" className="mt-6" onClick={() => navigate('/markets')}>
          <ArrowLeft /> {t('nav.markets')}
        </Button>
      </div>
    )
  }

  const d = details.data
  const series = chart.data?.[metric] ?? []
  const first = series[0]?.[1]
  const last = series.at(-1)?.[1]
  const periodChange = first && last ? ((last - first) / first) * 100 : null
  const metricOptions = (['prices', 'marketCaps', 'totalVolumes'] as const).map((value) => ({ value, label: t(`coin.metric.${value}`) }))

  return (
    <>
      <button
        type="button"
        onClick={() => navigate(-1)}
        className="mb-4 inline-flex items-center gap-1.5 text-sm text-muted-foreground outline-none hover:text-foreground focus-visible:ring-2 focus-visible:ring-ring"
      >
        <ArrowLeft className="size-4" /> {t('coin.back')}
      </button>

      {/* Cabecalho: nome, ranking e preco atual */}
      <div className="mb-6 flex flex-wrap items-end justify-between gap-6">
        <div className="flex items-center gap-4">
          <CoinAvatar src={image} symbol={d?.symbol ?? coinId} className="size-14 text-sm" />
          <div>
            {d ? (
              <h1 className="text-4xl">
                {d.name} <span className="font-sans text-lg text-muted-foreground uppercase">{d.symbol}</span>
              </h1>
            ) : (
              <Skeleton className="h-10 w-56" />
            )}
            {d?.marketCapRank && <p className="mt-1 text-sm text-muted-foreground">{t('coin.rank', { rank: d.marketCapRank })}</p>}
          </div>
        </div>

        <div className="flex items-end gap-6">
          <div className="text-right">
            <p className="text-sm text-muted-foreground">{t('coin.currentPrice')}</p>
            {price.data ? (
              <p className="num font-heading text-4xl font-medium">{money(price.data.price, currency)}</p>
            ) : price.error ? (
              <p className="text-sm text-muted-foreground">—</p>
            ) : (
              <Skeleton className="mt-1 h-10 w-44" />
            )}
            {d?.marketData && <Change value={d.marketData.priceChangePercentage24h} className="text-sm" />}
          </div>
          <CurrencySelect className="w-24" />
        </div>
      </div>

      {details.error && <ErrorState error={details.error} onRetry={() => details.refetch()} className="mb-6" />}

      <div className="grid gap-4 lg:grid-cols-[1fr_18rem]">
        <Panel
          title={t('coin.chart')}
          action={<Segmented label={t('coin.chart')} options={metricOptions} value={metric} onChange={setMetric} />}
        >
          <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
            <Segmented
              label={t('coin.chart')}
              options={PERIODS.map((value) => ({ value, label: t(`coin.period.${value}`) }))}
              value={period}
              onChange={choosePeriod}
            />
            {periodChange !== null && (
              <p className="flex items-center gap-2 text-sm text-muted-foreground">
                {t('coin.periodChange')} <Change value={periodChange} />
              </p>
            )}
          </div>

          {period === 'custom' && (
            <form onSubmit={applyRange} className="mb-4 flex flex-wrap items-end gap-3">
              <div className="space-y-1.5">
                <Label htmlFor="from" className="text-xs text-muted-foreground">{t('coin.from')}</Label>
                <Input id="from" type="date" value={from} min={toInputDate(now - 365 * DAY)} max={to} onChange={(e) => setFrom(e.target.value)} className="w-40" />
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="to" className="text-xs text-muted-foreground">{t('coin.to')}</Label>
                <Input id="to" type="date" value={to} min={from} max={toInputDate(now)} onChange={(e) => setTo(e.target.value)} className="w-40" />
              </div>
              <Button type="submit" variant="outline">{t('coin.apply')}</Button>
              {rangeError && <p role="alert" className="w-full text-xs text-destructive">{rangeError}</p>}
            </form>
          )}

          {chart.error ? (
            <ErrorState error={chart.error} onRetry={() => chart.refetch()} />
          ) : chart.isPending ? (
            <Skeleton className="h-95 w-full" />
          ) : series.length === 0 ? (
            <p className="py-16 text-center text-sm text-muted-foreground">{t('coin.noChartData')}</p>
          ) : (
            <div className={chart.isPlaceholderData ? 'opacity-60 transition-opacity' : undefined}>
              <HistoryChart
                height={380}
                points={series}
                currency={currency}
                showTime={window.kind === 'days' ? window.days <= 1 : window.to - window.from <= 2 * 86_400}
                ariaLabel={`${d?.name ?? coinId}: ${t(`coin.metric.${metric}`)}`}
              />
            </div>
          )}
        </Panel>

        <div className="flex flex-col gap-4">
          <Panel title={t('coin.marketCap')}>
            {d?.marketData ? (
              <>
                <p className="num font-heading text-3xl font-medium">
                  {money(d.marketData.marketCap[currency] ?? d.marketData.marketCap.usd, d.marketData.marketCap[currency] !== undefined ? currency : 'usd', { compact: true })}
                </p>
                <p className="mt-2 flex items-center gap-2 text-sm text-muted-foreground">
                  {t('coin.change24h')} <Change value={d.marketData.priceChangePercentage24h} />
                </p>
              </>
            ) : (
              <Skeleton className="h-16 w-full" />
            )}
          </Panel>

          <Panel title={t('coin.otherCurrencies')}>
            {d?.marketData ? (
              <dl className="num divide-y divide-border text-sm">
                {OTHER_CURRENCIES.filter((code) => d.marketData!.currentPrice[code] !== undefined).map((code) => (
                  <div key={code} className="flex items-center justify-between py-2">
                    <dt className="text-muted-foreground uppercase">{code}</dt>
                    <dd className={code === currency ? 'font-medium text-primary' : undefined}>{money(d.marketData!.currentPrice[code], code)}</dd>
                  </div>
                ))}
              </dl>
            ) : (
              <Skeleton className="h-56 w-full" />
            )}
          </Panel>

          <Link to="/converter" className="text-sm text-primary underline-offset-4 hover:underline">
            {t('nav.converter')}
          </Link>
        </div>
      </div>
    </>
  )
}
