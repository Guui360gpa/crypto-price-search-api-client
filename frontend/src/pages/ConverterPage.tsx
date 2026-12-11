import { ArrowLeftRight } from 'lucide-react'
import { useMemo, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { ErrorState } from '@/components/ErrorState'
import { NativeSelect } from '@/components/NativeSelect'
import { PageHeader, Panel } from '@/components/Page'
import { Segmented } from '@/components/Segmented'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { useExchangeRates } from '@/hooks/queries'
import { useFormat } from '@/lib/format'
import type { ExchangeRate } from '@/types/api'

type Filter = 'all' | ExchangeRate['type']
const TYPE_ORDER: ExchangeRate['type'][] = ['fiat', 'crypto', 'commodity']

export function ConverterPage() {
  const { t, i18n } = useTranslation()
  const { number } = useFormat()
  const rates = useExchangeRates()
  const [amount, setAmount] = useState('1')
  const [from, setFrom] = useState('btc')
  const [to, setTo] = useState(() => (i18n.language === 'en' ? 'usd' : 'brl'))
  const [filter, setFilter] = useState<Filter>('all')

  const entries = useMemo(
    () =>
      Object.entries(rates.data?.rates ?? {}).sort(
        ([, a], [, b]) => TYPE_ORDER.indexOf(a.type) - TYPE_ORDER.indexOf(b.type) || a.name.localeCompare(b.name),
      ),
    [rates.data],
  )

  const fromRate = rates.data?.rates[from]
  const toRate = rates.data?.rates[to]
  const parsed = Number.parseFloat(amount.replace(',', '.'))
  // Todas as cotacoes sao relativas ao BTC: converte passando por ele
  const unitRate = fromRate && toRate ? toRate.value / fromRate.value : null
  const result = unitRate !== null && Number.isFinite(parsed) ? parsed * unitRate : null
  const digits = (value: number) => ({ maximumFractionDigits: Math.abs(value) >= 1 ? 2 : 8 })

  const options = (
    <>
      {TYPE_ORDER.map((type) => (
        <optgroup key={type} label={t(`converter.filter.${type}`)}>
          {entries.filter(([, r]) => r.type === type).map(([code, r]) => (
            <option key={code} value={code}>{code.toUpperCase()} · {r.name}</option>
          ))}
        </optgroup>
      ))}
    </>
  )

  const visible = filter === 'all' ? entries : entries.filter(([, r]) => r.type === filter)

  return (
    <>
      <PageHeader title={t('converter.title')} description={t('converter.subtitle')} />
      {rates.error ? (
        <ErrorState error={rates.error} onRetry={() => rates.refetch()} />
      ) : (
        <div className="grid gap-4 xl:grid-cols-[26rem_1fr]">
          <Panel className="self-start">
            {rates.isPending ? (
              <Skeleton className="h-72 w-full" />
            ) : (
              <div className="space-y-5">
                <div className="space-y-1.5">
                  <Label htmlFor="amount">{t('converter.amount')}</Label>
                  <Input id="amount" inputMode="decimal" value={amount} onChange={(e) => setAmount(e.target.value)} className="num h-11 text-lg" />
                </div>
                <div className="flex items-end gap-2">
                  <div className="min-w-0 flex-1 space-y-1.5">
                    <Label htmlFor="from">{t('converter.from')}</Label>
                    <NativeSelect id="from" value={from} onChange={(e) => setFrom(e.target.value)} className="w-full">{options}</NativeSelect>
                  </div>
                  <Button variant="outline" size="icon-lg" aria-label={t('converter.swap')} onClick={() => { setFrom(to); setTo(from) }}>
                    <ArrowLeftRight />
                  </Button>
                  <div className="min-w-0 flex-1 space-y-1.5">
                    <Label htmlFor="to">{t('converter.to')}</Label>
                    <NativeSelect id="to" value={to} onChange={(e) => setTo(e.target.value)} className="w-full">{options}</NativeSelect>
                  </div>
                </div>

                <output htmlFor="amount from to" aria-live="polite" className="block border-t border-border pt-5">
                  <span className="block text-sm text-muted-foreground">
                    {t('converter.result', { amount: Number.isFinite(parsed) ? number(parsed) : '—', from: from.toUpperCase() })}
                  </span>
                  <span className="num mt-1 block font-heading text-4xl font-medium break-all">
                    {result !== null ? number(result, digits(result)) : '—'}{' '}
                    <span className="font-sans text-lg text-brass">{toRate?.unit ?? to.toUpperCase()}</span>
                  </span>
                  {unitRate !== null && (
                    <span className="num mt-2 block text-xs text-muted-foreground">
                      {t('converter.rateLine', { from: from.toUpperCase(), value: number(unitRate, digits(unitRate)), to: to.toUpperCase() })}
                    </span>
                  )}
                </output>
              </div>
            )}
          </Panel>

          <Panel
            title={t('converter.ratesTitle')}
            description={t('converter.ratesHelp')}
            bodyClassName="px-3 pb-3 pt-3"
          >
            <Segmented
              className="mx-2 mb-3"
              label={t('converter.ratesTitle')}
              value={filter}
              onChange={setFilter}
              options={(['all', 'fiat', 'crypto', 'commodity'] as const).map((value) => ({ value, label: t(`converter.filter.${value}`) }))}
            />
            {rates.isPending ? (
              <Skeleton className="h-96 w-full" />
            ) : (
              <div className="max-h-[32rem] overflow-y-auto">
                <Table className="num">
                  <TableHeader className="sticky top-0 bg-card">
                    <TableRow className="hover:bg-transparent">
                      <TableHead className="text-xs text-muted-foreground">{t('converter.name')}</TableHead>
                      <TableHead className="text-xs text-muted-foreground">{t('converter.type')}</TableHead>
                      <TableHead className="text-right text-xs text-muted-foreground">{t('converter.value')}</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {visible.map(([code, rate]) => (
                      <TableRow key={code}>
                        <TableCell>
                          <span className="font-medium">{rate.name}</span> <span className="text-xs text-muted-foreground uppercase">{code}</span>
                        </TableCell>
                        <TableCell className="text-muted-foreground">{t(`converter.filter.${rate.type}`)}</TableCell>
                        <TableCell className="text-right">
                          {number(rate.value, digits(rate.value))} <span className="text-muted-foreground">{rate.unit}</span>
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </div>
            )}
          </Panel>
        </div>
      )}
    </>
  )
}
