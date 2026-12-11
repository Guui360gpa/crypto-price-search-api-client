import { ChevronLeft, ChevronRight } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { useSearchParams } from 'react-router'
import { CoinTable } from '@/components/CoinTable'
import { ErrorState } from '@/components/ErrorState'
import { NativeSelect } from '@/components/NativeSelect'
import { PageHeader, Panel } from '@/components/Page'
import { CurrencySelect } from '@/components/Preferences'
import { Button } from '@/components/ui/button'
import { Label } from '@/components/ui/label'
import { useMarkets } from '@/hooks/queries'
import { usePreferences } from '@/lib/preferences'
import type { Order } from '@/types/api'

const ORDERS: Order[] = ['MARKET_CAP_DESC', 'MARKET_CAP_ASC', 'VOLUME_DESC', 'VOLUME_ASC', 'ID_ASC', 'ID_DESC']
const PAGE_SIZE = 25

export function MarketsPage() {
  const { t } = useTranslation()
  const { currency } = usePreferences()
  const [params, setParams] = useSearchParams()

  const order = ORDERS.includes(params.get('order') as Order) ? (params.get('order') as Order) : 'MARKET_CAP_DESC'
  const page = Math.max(Number.parseInt(params.get('page') ?? '1', 10) || 1, 1)

  // A API pagina a partir de 0; a URL mostra a partir de 1
  const markets = useMarkets(currency, order, page - 1, PAGE_SIZE)
  const slice = markets.data

  const update = (next: { order?: Order; page?: number }) => {
    const search = new URLSearchParams(params)
    if (next.order) search.set('order', next.order)
    search.set('page', String(next.page ?? 1))
    setParams(search)
    window.scrollTo({ top: 0 })
  }

  return (
    <>
      <PageHeader
        title={t('markets.title')}
        description={t('markets.subtitle')}
        actions={
          <>
            <div className="space-y-1.5">
              <Label htmlFor="order" className="text-xs text-muted-foreground">{t('markets.orderBy')}</Label>
              <NativeSelect id="order" value={order} onChange={(event) => update({ order: event.target.value as Order })} className="w-52">
                {ORDERS.map((value) => (
                  <option key={value} value={value}>{t(`markets.order.${value}`)}</option>
                ))}
              </NativeSelect>
            </div>
            <div className="space-y-1.5">
              <Label htmlFor="currency" className="text-xs text-muted-foreground">{t('prefs.currency')}</Label>
              <CurrencySelect id="currency" className="w-24" />
            </div>
          </>
        }
      />

      <Panel bodyClassName="px-3 pt-2 pb-3">
        {markets.error ? (
          <ErrorState error={markets.error} onRetry={() => markets.refetch()} />
        ) : slice && slice.content.length === 0 ? (
          <p className="p-4 text-sm text-muted-foreground">{t('markets.empty')}</p>
        ) : (
          <div className={markets.isPlaceholderData ? 'opacity-60 transition-opacity' : undefined}>
            <CoinTable coins={slice?.content} currency={currency} loading={markets.isPending} skeletonRows={PAGE_SIZE} />
          </div>
        )}

        <nav className="mt-3 flex items-center justify-between gap-3 px-2" aria-label={t('markets.page', { page })}>
          <Button variant="outline" disabled={page <= 1 || markets.isFetching} onClick={() => update({ order, page: page - 1 })}>
            <ChevronLeft /> {t('markets.previous')}
          </Button>
          <span className="num text-sm text-muted-foreground">{t('markets.page', { page })}</span>
          <Button variant="outline" disabled={!slice || slice.last || markets.isFetching} onClick={() => update({ order, page: page + 1 })}>
            {t('markets.next')} <ChevronRight />
          </Button>
        </nav>
      </Panel>
    </>
  )
}
