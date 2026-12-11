import { cn } from '@/lib/utils'

// A lupa de joalheiro: aro de latao, uma gema lapidada vista atraves da lente
export function LoupeMark({ className }: { className?: string }) {
  return (
    <svg viewBox="0 0 40 40" fill="none" aria-hidden="true" className={cn('size-8', className)}>
      <circle cx="17" cy="17" r="12.5" stroke="var(--brass)" strokeWidth="3" />
      <path d="M26.2 26.2 35 35" stroke="var(--brass)" strokeWidth="4.2" strokeLinecap="round" />
      <g stroke="currentColor" strokeWidth="1.3" strokeLinejoin="round" opacity="0.9">
        <path d="M11 14.5h12l-6 9.5z" />
        <path d="M13.2 11.2h7.6L23 14.5H11z" />
        <path d="M15.4 14.5 17 24l1.6-9.5M15.4 14.5l1.6-3.3 1.6 3.3" opacity="0.6" />
      </g>
    </svg>
  )
}

export function Logo({ className, compact = false }: { className?: string; compact?: boolean }) {
  return (
    <span className={cn('inline-flex items-center gap-2.5', className)}>
      <LoupeMark />
      {!compact && (
        <span className="font-heading text-xl font-semibold tracking-tight">
          Token<span className="text-brass">Loupe</span>
        </span>
      )}
    </span>
  )
}
