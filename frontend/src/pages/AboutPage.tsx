import { ArrowLeftRight, Crosshair, Flame, Gem, LayoutDashboard, LineChart, Search, ShieldCheck } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { AppLayout } from '@/components/AppLayout'
import { LoupeMark } from '@/components/Logo'
import { PublicLayout } from '@/components/PublicLayout'
import { buttonVariants } from '@/components/ui/button'
import { useAuth } from '@/lib/auth'
import { cn } from '@/lib/utils'

function AboutContent() {
  const { t } = useTranslation()
  const { isAuthenticated } = useAuth()

  const values = [
    { icon: Crosshair, title: t('about.precisionTitle'), text: t('about.precisionText') },
    { icon: ShieldCheck, title: t('about.trustTitle'), text: t('about.trustText') },
    { icon: Gem, title: t('about.valueTitle'), text: t('about.valueText') },
  ]
  const features = [
    { icon: LayoutDashboard, text: t('about.featureDashboard') },
    { icon: LineChart, text: t('about.featureMarkets') },
    { icon: Search, text: t('about.featureCoin') },
    { icon: Flame, text: t('about.featureTrending') },
    { icon: ArrowLeftRight, text: t('about.featureConverter') },
  ]

  return (
    <article className="mx-auto max-w-4xl pb-16">
      {/* Abertura: o nome, como verbete */}
      <header className="grid items-center gap-10 py-10 md:grid-cols-[1fr_auto] md:py-16">
        <div>
          <p className="text-sm text-muted-foreground">{t('about.title')}</p>
          <h1 className="mt-3 text-5xl leading-[1.05] sm:text-6xl">
            Token<span className="text-brass">Loupe</span>
          </h1>
          <p className="mt-2 font-heading text-2xl text-muted-foreground italic">{t('brand.slogan')}</p>
          <p className="mt-6 max-w-xl text-lg leading-relaxed">{t('about.lead')}</p>
        </div>
        <LoupeMark className="hidden size-44 text-foreground md:block" />
      </header>

      <section className="border-t border-border py-10">
        <h2 className="text-3xl">{t('about.nameTitle')}</h2>
        <dl className="mt-6 grid gap-8 sm:grid-cols-2">
          {[
            { term: t('about.tokenTerm'), text: t('about.tokenText') },
            { term: t('about.loupeTerm'), text: t('about.loupeText') },
          ].map(({ term, text }) => (
            <div key={term}>
              <dt className="font-heading text-2xl text-brass italic">{term}</dt>
              <dd className="mt-2 leading-relaxed text-muted-foreground">{text}</dd>
            </div>
          ))}
        </dl>
      </section>

      <section className="border-t border-border py-10">
        <h2 className="text-3xl">{t('about.valuesTitle')}</h2>
        <ul className="mt-6 grid gap-4 md:grid-cols-3">
          {values.map(({ icon: Icon, title, text }) => (
            <li key={title} className="rounded-xl border border-border bg-card p-5">
              <Icon className="size-6 text-brass" aria-hidden="true" />
              <h3 className="mt-4 text-xl">{title}</h3>
              <p className="mt-2 text-sm leading-relaxed text-muted-foreground">{text}</p>
            </li>
          ))}
        </ul>
      </section>

      <section className="border-t border-border py-10">
        <h2 className="text-3xl">{t('about.featuresTitle')}</h2>
        <ul className="mt-6 space-y-4">
          {features.map(({ icon: Icon, text }) => (
            <li key={text} className="flex gap-4">
              <span className="grid size-9 shrink-0 place-items-center rounded-full bg-muted">
                <Icon className="size-4 text-brass" aria-hidden="true" />
              </span>
              <p className="pt-1.5 leading-relaxed">{text}</p>
            </li>
          ))}
        </ul>
      </section>

      <section className="grid gap-8 border-t border-border py-10 sm:grid-cols-2">
        <div>
          <h2 className="text-2xl">{t('about.sourceTitle')}</h2>
          <p className="mt-2 leading-relaxed text-muted-foreground">
            {t('about.sourceText')}{' '}
            <a href="https://www.coingecko.com" target="_blank" rel="noreferrer" className="text-primary underline-offset-4 hover:underline">
              coingecko.com
            </a>
          </p>
        </div>
        <div>
          <h2 className="text-2xl">{t('about.disclaimerTitle')}</h2>
          <p className="mt-2 leading-relaxed text-muted-foreground">{t('about.disclaimerText')}</p>
        </div>
      </section>

      <div className="border-t border-border pt-10">
        <Link to={isAuthenticated ? '/' : '/register'} className={cn(buttonVariants({ size: 'lg' }), 'h-11 px-5 text-base')}>
          {isAuthenticated ? t('about.ctaAuthenticated') : t('about.cta')}
        </Link>
      </div>
    </article>
  )
}

// Publica: com login, aparece dentro do app; sem login, com cabecalho publico
export function AboutPage() {
  const { isAuthenticated } = useAuth()
  return isAuthenticated ? (
    <AppLayout><AboutContent /></AppLayout>
  ) : (
    <PublicLayout><AboutContent /></PublicLayout>
  )
}
