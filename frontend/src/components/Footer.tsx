import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { cn } from '@/lib/utils'

export function Footer({ className }: { className?: string }) {
  const { t } = useTranslation()
  return (
    <footer className={cn('flex flex-col gap-2 border-t border-border py-6 text-xs text-muted-foreground sm:flex-row sm:items-center sm:justify-between', className)}>
      <p>
        <span className="font-heading text-sm whitespace-nowrap text-foreground italic">{t('brand.slogan')}</span>
      </p>
      <p className="flex flex-wrap gap-x-4 gap-y-1">
        <a href="https://www.coingecko.com" target="_blank" rel="noreferrer" className="underline-offset-4 hover:text-foreground hover:underline">
          {t('footer.data')}
        </a>
        <span>{t('footer.disclaimer')}</span>
        <Link to="/about" className="underline-offset-4 hover:text-foreground hover:underline">
          {t('nav.about')}
        </Link>
      </p>
    </footer>
  )
}
