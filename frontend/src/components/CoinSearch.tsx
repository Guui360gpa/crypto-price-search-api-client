import { Loader2, Search } from 'lucide-react'
import { useEffect, useId, useRef, useState } from 'react'
import { useTranslation } from 'react-i18next'
import { useNavigate } from 'react-router'
import { CoinAvatar } from '@/components/CoinAvatar'
import { useSearch } from '@/hooks/queries'
import { useDebounced } from '@/hooks/useDebounced'
import { errorKey } from '@/lib/errors'
import { cn } from '@/lib/utils'

const MAX_RESULTS = 8

// Combobox de busca: o debounce evita uma chamada a CoinGecko a cada tecla
export function CoinSearch({ className }: { className?: string }) {
  const { t } = useTranslation()
  const navigate = useNavigate()
  const listId = useId()
  const rootRef = useRef<HTMLDivElement>(null)
  const [text, setText] = useState('')
  const [open, setOpen] = useState(false)
  const [active, setActive] = useState(0)
  const query = useDebounced(text.trim())
  const { data, isFetching, error } = useSearch(query)
  const results = (data?.coins ?? []).slice(0, MAX_RESULTS)
  const waiting = text.trim() !== query || isFetching

  useEffect(() => {
    const close = (event: MouseEvent) => {
      if (!rootRef.current?.contains(event.target as Node)) setOpen(false)
    }
    document.addEventListener('mousedown', close)
    return () => document.removeEventListener('mousedown', close)
  }, [])

  const go = (coinId: string) => {
    setOpen(false)
    setText('')
    navigate(`/coins/${coinId}`)
  }

  const onKeyDown = (event: React.KeyboardEvent<HTMLInputElement>) => {
    if (event.key === 'Escape') return setOpen(false)
    if (!results.length) return
    if (event.key === 'ArrowDown') {
      event.preventDefault()
      setOpen(true)
      setActive((i) => (i + 1) % results.length)
    } else if (event.key === 'ArrowUp') {
      event.preventDefault()
      setActive((i) => (i - 1 + results.length) % results.length)
    } else if (event.key === 'Enter' && open) {
      event.preventDefault()
      go(results[active].id)
    }
  }

  const showPanel = open && text.trim().length > 0

  return (
    <div ref={rootRef} className={cn('relative w-full max-w-sm', className)}>
      <Search className="pointer-events-none absolute top-1/2 left-3 size-4 -translate-y-1/2 text-muted-foreground" aria-hidden="true" />
      <input
        type="search"
        role="combobox"
        aria-label={t('search.label')}
        aria-expanded={showPanel}
        aria-controls={listId}
        aria-autocomplete="list"
        aria-activedescendant={showPanel && results[active] ? `${listId}-${results[active].id}` : undefined}
        placeholder={t('search.placeholder')}
        value={text}
        onChange={(event) => {
          setText(event.target.value)
          setActive(0)
          setOpen(true)
        }}
        onFocus={() => setOpen(true)}
        onKeyDown={onKeyDown}
        className="h-9 w-full rounded-lg border border-input bg-transparent pr-9 pl-9 [&::-webkit-search-cancel-button]:hidden text-sm outline-none placeholder:text-muted-foreground focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/50 dark:bg-input/30"
      />
      {waiting && text.trim().length >= 2 && (
        <Loader2 className="absolute top-1/2 right-3 size-4 -translate-y-1/2 animate-spin text-muted-foreground" aria-hidden="true" />
      )}

      {showPanel && (
        <div className="absolute inset-x-0 top-full z-50 mt-1.5 overflow-hidden rounded-lg border border-border bg-popover text-popover-foreground shadow-xl shadow-black/20">
          {text.trim().length < 2 ? (
            <p className="px-3 py-2.5 text-sm text-muted-foreground">{t('search.minChars')}</p>
          ) : error ? (
            <p className="px-3 py-2.5 text-sm text-muted-foreground">{t(errorKey(error))}</p>
          ) : waiting && !results.length ? (
            <p className="px-3 py-2.5 text-sm text-muted-foreground">{t('search.searching')}</p>
          ) : !results.length ? (
            <p className="px-3 py-2.5 text-sm text-muted-foreground">{t('search.noResults', { query })}</p>
          ) : null}
          <ul id={listId} role="listbox" aria-label={t('search.label')}>
            {results.map((coin, index) => (
              <li
                key={coin.id}
                id={`${listId}-${coin.id}`}
                role="option"
                aria-selected={index === active}
                onMouseEnter={() => setActive(index)}
                onMouseDown={(event) => event.preventDefault()}
                onClick={() => go(coin.id)}
                className={cn('flex cursor-pointer items-center gap-3 px-3 py-2 text-sm', index === active && 'bg-accent')}
              >
                <CoinAvatar src={coin.thumb} symbol={coin.symbol} className="size-6" />
                <span className="min-w-0 flex-1 truncate">{coin.name}</span>
                <span className="text-xs text-muted-foreground uppercase">{coin.symbol}</span>
                {coin.marketCapRank && <span className="num w-10 text-right text-xs text-muted-foreground">#{coin.marketCapRank}</span>}
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  )
}
