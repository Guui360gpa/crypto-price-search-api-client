import { Cell, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import { useTranslation } from 'react-i18next'
import { useFormat } from '@/lib/format'

// Cores categoricas em ordem fixa (validadas para daltonismo); "Outras" em cinza
const SLOTS = ['var(--series-1)', 'var(--series-2)', 'var(--series-3)', 'var(--series-4)', 'var(--series-5)']
const TOP = SLOTS.length

export function DominanceDonut({ shares }: { shares: Record<string, number> }) {
  const { t } = useTranslation()
  const { percent } = useFormat()

  const sorted = Object.entries(shares).sort(([, a], [, b]) => b - a)
  const top = sorted.slice(0, TOP).map(([symbol, value], i) => ({ name: symbol.toUpperCase(), value, color: SLOTS[i] }))
  const rest = 100 - top.reduce((sum, s) => sum + s.value, 0)
  const data = rest > 0.01 ? [...top, { name: t('dashboard.others'), value: rest, color: 'var(--series-other)' }] : top

  return (
    <div className="flex flex-col items-center gap-6 sm:flex-row">
      <div className="size-44 shrink-0" role="img" aria-label={t('dashboard.dominanceHelp')}>
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={data}
              dataKey="value"
              nameKey="name"
              innerRadius="62%"
              outerRadius="100%"
              startAngle={90}
              endAngle={-270}
              stroke="var(--card)"
              strokeWidth={2}
              isAnimationActive={false}
            >
              {data.map((slice) => (
                <Cell key={slice.name} fill={slice.color} />
              ))}
            </Pie>
            <Tooltip
              content={({ active, payload }) => {
                const slice = active && payload?.[0]?.payload as { name: string; value: number } | undefined
                if (!slice) return null
                return (
                  <div className="rounded-lg border border-border bg-popover px-3 py-2 text-xs text-popover-foreground shadow-lg">
                    <span className="font-medium">{slice.name}</span> <span className="num">{percent(slice.value)}</span>
                  </div>
                )
              }}
            />
          </PieChart>
        </ResponsiveContainer>
      </div>
      {/* Legenda em lista: nome e valor em texto, a cor so identifica */}
      <ul className="w-full space-y-2 text-sm">
        {data.map((slice) => (
          <li key={slice.name} className="flex items-center gap-2.5">
            <span className="size-2.5 shrink-0 rounded-full" style={{ background: slice.color }} aria-hidden="true" />
            <span className="flex-1">{slice.name}</span>
            <span className="num text-muted-foreground">{percent(slice.value)}</span>
          </li>
        ))}
      </ul>
    </div>
  )
}
