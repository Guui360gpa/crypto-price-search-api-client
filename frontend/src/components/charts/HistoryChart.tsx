import { useId } from 'react'
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { useFormat } from '@/lib/format'

type Props = {
  points: [number, number][]
  currency: string
  height?: number
  // Periodos de ate 2 dias mostram hora no eixo
  showTime?: boolean
  ariaLabel: string
}

// Uma serie, uma escala: preco, capitalizacao ou volume, nunca dois eixos juntos
export function HistoryChart({ points, currency, height = 320, showTime = false, ariaLabel }: Props) {
  const { money, date } = useFormat()
  const gradientId = useId()
  const data = points.map(([time, value]) => ({ time, value }))

  return (
    <div role="img" aria-label={ariaLabel} style={{ height }}>
      <ResponsiveContainer width="100%" height="100%">
        <AreaChart data={data} margin={{ top: 8, right: 4, bottom: 0, left: 4 }}>
          <defs>
            <linearGradient id={gradientId} x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="var(--chart-line)" stopOpacity={0.28} />
              <stop offset="100%" stopColor="var(--chart-line)" stopOpacity={0} />
            </linearGradient>
          </defs>
          <CartesianGrid vertical={false} stroke="var(--chart-grid)" />
          <XAxis
            dataKey="time"
            type="number"
            scale="time"
            domain={['dataMin', 'dataMax']}
            tickFormatter={(value: number) => date(value, showTime ? { hour: '2-digit', minute: '2-digit' } : { day: '2-digit', month: 'short' })}
            tick={{ fill: 'var(--muted-foreground)', fontSize: 12 }}
            tickLine={false}
            axisLine={false}
            minTickGap={40}
          />
          <YAxis
            dataKey="value"
            domain={['auto', 'auto']}
            tickFormatter={(value: number) => money(value, currency, { compact: true })}
            tick={{ fill: 'var(--muted-foreground)', fontSize: 12 }}
            tickLine={false}
            axisLine={false}
            width={72}
            orientation="right"
          />
          <Tooltip
            cursor={{ stroke: 'var(--muted-foreground)', strokeDasharray: '3 3' }}
            content={({ active, payload }) => {
              const point = active && payload?.[0]?.payload as { time: number; value: number } | undefined
              if (!point) return null
              return (
                <div className="rounded-lg border border-border bg-popover px-3 py-2 text-xs text-popover-foreground shadow-lg">
                  <p className="text-muted-foreground">{date(point.time, { dateStyle: 'medium', timeStyle: showTime ? 'short' : undefined })}</p>
                  <p className="num mt-0.5 text-sm font-medium">{money(point.value, currency)}</p>
                </div>
              )
            }}
          />
          <Area
            type="monotone"
            dataKey="value"
            stroke="var(--chart-line)"
            strokeWidth={2}
            fill={`url(#${gradientId})`}
            activeDot={{ r: 4, fill: 'var(--chart-line)', stroke: 'var(--card)', strokeWidth: 2 }}
            isAnimationActive={false}
          />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  )
}
