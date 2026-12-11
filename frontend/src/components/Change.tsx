import { ArrowDownRight, ArrowUpRight } from 'lucide-react'
import { useFormat } from '@/lib/format'
import { cn } from '@/lib/utils'

// Variacao percentual: cor + seta + sinal, para nao depender so da cor
export function Change({ value, className }: { value: number | null | undefined; className?: string }) {
  const { percent } = useFormat()
  if (value === null || value === undefined) return <span className="text-muted-foreground">—</span>
  const up = value >= 0
  const Icon = up ? ArrowUpRight : ArrowDownRight
  return (
    <span className={cn('num inline-flex items-center gap-0.5 font-medium', up ? 'text-up' : 'text-down', className)}>
      <Icon className="size-3.5" aria-hidden="true" />
      {percent(value, { signed: true })}
    </span>
  )
}
