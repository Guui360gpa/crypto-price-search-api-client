import { useTranslation } from 'react-i18next'
import { Link, useNavigate } from 'react-router'
import { Change } from '@/components/Change'
import { CoinAvatar } from '@/components/CoinAvatar'
import { Skeleton } from '@/components/ui/skeleton'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import { useFormat } from '@/lib/format'
import { cn } from '@/lib/utils'
import type { MarketCoin } from '@/types/api'

type Props = {
  coins: MarketCoin[] | undefined
  currency: string
  loading?: boolean
  // Versao compacta para o painel: menos colunas
  compact?: boolean
  skeletonRows?: number
}

export function CoinTable({ coins, currency, loading, compact = false, skeletonRows = 10 }: Props) {
  const { t } = useTranslation()
  const { money } = useFormat()
  const navigate = useNavigate()
  const right = 'text-right'
  const head = 'text-xs font-medium text-muted-foreground'

  return (
    <Table className="num">
      <TableHeader>
        <TableRow className="hover:bg-transparent">
          <TableHead className={cn(head, 'w-10')}>{t('markets.rank')}</TableHead>
          <TableHead className={head}>{t('markets.coin')}</TableHead>
          <TableHead className={cn(head, right)}>{t('markets.price')}</TableHead>
          <TableHead className={cn(head, right)}>{t('markets.change24h')}</TableHead>
          {!compact && <TableHead className={cn(head, right, 'hidden xl:table-cell')}>{t('markets.high24h')}</TableHead>}
          {!compact && <TableHead className={cn(head, right, 'hidden xl:table-cell')}>{t('markets.low24h')}</TableHead>}
          <TableHead className={cn(head, right, 'hidden md:table-cell')}>{t('markets.volume')}</TableHead>
          <TableHead className={cn(head, right, 'hidden sm:table-cell')}>{t('markets.marketCap')}</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody>
        {loading && !coins
          ? Array.from({ length: skeletonRows }, (_, i) => (
              <TableRow key={i}>
                <TableCell colSpan={compact ? 6 : 8}>
                  <Skeleton className="h-6 w-full" />
                </TableCell>
              </TableRow>
            ))
          : coins?.map((coin) => (
              <TableRow key={coin.id} className="cursor-pointer" onClick={() => navigate(`/coins/${coin.id}`)}>
                <TableCell className="text-muted-foreground">{coin.marketCapRank ?? '—'}</TableCell>
                <TableCell>
                  <Link
                    to={`/coins/${coin.id}`}
                    onClick={(event) => event.stopPropagation()}
                    className="flex items-center gap-2.5 rounded outline-none focus-visible:ring-2 focus-visible:ring-ring"
                  >
                    <CoinAvatar src={coin.image} symbol={coin.symbol} className="size-6" />
                    <span className="max-w-40 truncate font-medium">{coin.name}</span>
                    <span className="text-xs text-muted-foreground uppercase">{coin.symbol}</span>
                  </Link>
                </TableCell>
                <TableCell className={right}>{money(coin.currentPrice, currency)}</TableCell>
                <TableCell className={right}>
                  <Change value={coin.priceChangePercentage24h} />
                </TableCell>
                {!compact && <TableCell className={cn(right, 'hidden xl:table-cell')}>{money(coin.high24h, currency)}</TableCell>}
                {!compact && <TableCell className={cn(right, 'hidden xl:table-cell')}>{money(coin.low24h, currency)}</TableCell>}
                <TableCell className={cn(right, 'hidden md:table-cell')}>{money(coin.totalVolume, currency, { compact: true })}</TableCell>
                <TableCell className={cn(right, 'hidden sm:table-cell')}>{money(coin.marketCap, currency, { compact: true })}</TableCell>
              </TableRow>
            ))}
      </TableBody>
    </Table>
  )
}
