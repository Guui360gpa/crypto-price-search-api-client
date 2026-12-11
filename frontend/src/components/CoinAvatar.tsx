import { cn } from '@/lib/utils'

export function CoinAvatar({ src, symbol, className }: { src: string | null | undefined; symbol: string; className?: string }) {
  if (!src) {
    return (
      <span className={cn('grid size-7 shrink-0 place-items-center rounded-full bg-muted text-[0.6rem] font-semibold text-muted-foreground', className)}>
        {symbol.slice(0, 3).toUpperCase()}
      </span>
    )
  }
  return <img src={src} alt="" loading="lazy" className={cn('size-7 shrink-0 rounded-full bg-muted', className)} />
}
