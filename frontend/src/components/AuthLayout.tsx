import type { ReactNode } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { Footer } from '@/components/Footer'
import { Logo } from '@/components/Logo'
import { LanguageSwitcher, ThemeToggle } from '@/components/Preferences'

// Ilustracao da marca: a lente da lupa ampliando um trecho de grafico
function LoupeIllustration() {
  return (
    <svg viewBox="0 0 420 420" className="w-full max-w-sm" aria-hidden="true">
      <defs>
        <clipPath id="lens">
          <circle cx="190" cy="190" r="128" />
        </clipPath>
        <radialGradient id="glass" cx="38%" cy="32%" r="75%">
          <stop offset="0%" stopColor="#eeeaf4" stopOpacity="0.14" />
          <stop offset="60%" stopColor="#eeeaf4" stopOpacity="0.03" />
          <stop offset="100%" stopColor="#eeeaf4" stopOpacity="0" />
        </radialGradient>
      </defs>
      {/* Linha de preco fina, fora da lente */}
      <path
        d="M0 300 L40 288 L70 296 L105 262 L140 270 L175 236 L205 248 L240 205 L275 220 L310 176 L345 190 L380 150 L420 160"
        fill="none" stroke="#eeeaf4" strokeOpacity="0.22" strokeWidth="1.5"
      />
      {/* A mesma linha, ampliada dentro da lente */}
      <g clipPath="url(#lens)">
        <rect x="40" y="40" width="300" height="300" fill="#1c2240" />
        <g transform="translate(-95 -95) scale(1.5)">
          {[180, 220, 260].map((y) => (
            <line key={y} x1="60" x2="320" y1={y} y2={y} stroke="#eeeaf4" strokeOpacity="0.07" />
          ))}
          <path
            d="M70 296 L105 262 L140 270 L175 236 L205 248 L240 205 L275 220 L310 176"
            fill="none" stroke="#d4b06a" strokeWidth="2" strokeLinejoin="round"
          />
          <circle cx="240" cy="205" r="4" fill="#d4b06a" stroke="#1c2240" strokeWidth="2" />
        </g>
        <circle cx="190" cy="190" r="128" fill="url(#glass)" />
      </g>
      <circle cx="190" cy="190" r="128" fill="none" stroke="#d4b06a" strokeWidth="14" />
      <circle cx="190" cy="190" r="136" fill="none" stroke="#d4b06a" strokeOpacity="0.35" strokeWidth="1" />
      <path d="M283 283 L370 370" stroke="#d4b06a" strokeWidth="26" strokeLinecap="round" />
      <path d="M283 283 L370 370" stroke="#21190a" strokeOpacity="0.25" strokeWidth="2" strokeDasharray="2 10" strokeLinecap="round" />
    </svg>
  )
}

export function AuthLayout({ children }: { children: ReactNode }) {
  const { t } = useTranslation()
  return (
    <div className="grid min-h-dvh lg:grid-cols-[1.05fr_1fr]">
      {/* O painel da marca e sempre "veludo", mesmo no tema claro */}
      <section className="dark relative hidden flex-col justify-between overflow-hidden bg-velvet p-10 text-foreground lg:flex">
        <Logo />
        <div className="flex flex-col items-start gap-8">
          <LoupeIllustration />
          <div className="max-w-md space-y-3">
            <h2 className="text-4xl leading-tight">{t('auth.panelTitle')}</h2>
            <p className="text-muted-foreground">{t('auth.panelBody')}</p>
          </div>
        </div>
        <p className="font-heading text-lg text-brass italic">{t('brand.slogan')}</p>
      </section>

      <section className="flex flex-col px-5 sm:px-10">
        <header className="flex items-center gap-2 py-5">
          <Link to="/login" className="lg:hidden" aria-label="TokenLoupe">
            <Logo />
          </Link>
          <div className="ml-auto flex items-center gap-2">
            <Link to="/about" className="px-2 text-sm text-muted-foreground underline-offset-4 hover:text-foreground hover:underline">
              {t('nav.about')}
            </Link>
            <LanguageSwitcher />
            <ThemeToggle />
          </div>
        </header>
        <main className="flex flex-1 items-center justify-center py-8">
          <div className="w-full max-w-sm">{children}</div>
        </main>
        <Footer />
      </section>
    </div>
  )
}
