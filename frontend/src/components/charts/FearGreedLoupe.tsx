import { useTranslation } from 'react-i18next'
import type { Sentiment } from '@/types/api'

const R = 74
const CENTER = 100
// Arco de 240 graus, aberto embaixo (onde fica o cabo da lupa)
const START = 150
const SWEEP = 240

function polar(angleDeg: number, radius = R) {
  const a = (angleDeg * Math.PI) / 180
  return [CENTER + radius * Math.cos(a), CENTER + radius * Math.sin(a)] as const
}

function arc(from: number, to: number, radius = R) {
  const [x1, y1] = polar(from, radius)
  const [x2, y2] = polar(to, radius)
  const large = to - from > 180 ? 1 : 0
  return `M ${x1} ${y1} A ${radius} ${radius} 0 ${large} 1 ${x2} ${y2}`
}

// Cinco faixas do indice, de medo (rubi) a ganancia (esmeralda), com neutro em cinza
const BANDS = [
  { until: 25, color: 'var(--down)', opacity: 1 },
  { until: 45, color: 'var(--down)', opacity: 0.45 },
  { until: 55, color: 'var(--muted-foreground)', opacity: 0.5 },
  { until: 75, color: 'var(--up)', opacity: 0.45 },
  { until: 100, color: 'var(--up)', opacity: 1 },
]

export function FearGreedLoupe({ value, sentiment }: { value: number; sentiment: Sentiment }) {
  const { t } = useTranslation()
  const clamped = Math.min(Math.max(value, 0), 100)
  const angle = START + (SWEEP * clamped) / 100
  const [mx, my] = polar(angle)
  const label = t(`sentiment.${sentiment}`)

  return (
    <figure className="flex flex-col items-center">
      <svg viewBox="0 0 200 200" className="w-full max-w-56" role="img" aria-label={`${t('dashboard.fearGreed')}: ${clamped}, ${label}`}>
        {/* Aro de latao da lupa */}
        <circle cx={CENTER} cy={CENTER} r="94" fill="none" stroke="var(--brass)" strokeWidth="6" />
        <circle cx={CENTER} cy={CENTER} r="88" fill="var(--muted)" opacity="0.35" />
        {BANDS.map((band, i) => {
          const previous = i === 0 ? 0 : BANDS[i - 1].until
          const from = START + (SWEEP * previous) / 100 + 1.2
          const to = START + (SWEEP * band.until) / 100 - 1.2
          return <path key={band.until} d={arc(from, to)} fill="none" stroke={band.color} strokeOpacity={band.opacity} strokeWidth="9" strokeLinecap="round" />
        })}
        <circle cx={mx} cy={my} r="8" fill="var(--foreground)" stroke="var(--card)" strokeWidth="3" />
        <text x={CENTER} y={CENTER + 8} textAnchor="middle" className="fill-foreground font-heading" fontSize="52" fontWeight="500">
          {clamped}
        </text>
        <text x={CENTER} y={CENTER + 34} textAnchor="middle" className="fill-muted-foreground" fontSize="13">
          {label}
        </text>
      </svg>
    </figure>
  )
}
