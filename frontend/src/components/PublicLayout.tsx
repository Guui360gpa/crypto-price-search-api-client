import type { ReactNode } from 'react'
import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { Footer } from '@/components/Footer'
import { Logo } from '@/components/Logo'
import { LanguageSwitcher, ThemeToggle } from '@/components/Preferences'
import { buttonVariants } from '@/components/ui/button'

export function PublicLayout({ children }: { children: ReactNode }) {
  const { t } = useTranslation()
  return (
    <div className="mx-auto flex min-h-dvh max-w-6xl flex-col px-4 sm:px-6">
      <header className="flex items-center gap-3 py-5">
        <Link to="/login" aria-label="TokenLoupe">
          <Logo />
        </Link>
        <div className="ml-auto flex items-center gap-2">
          <LanguageSwitcher />
          <ThemeToggle />
          <Link to="/login" className={buttonVariants({ variant: 'ghost', size: 'lg' })}>
            {t('nav.login')}
          </Link>
          <Link to="/register" className={buttonVariants({ size: 'lg' })}>
            {t('nav.register')}
          </Link>
        </div>
      </header>
      <main className="flex-1">{children}</main>
      <Footer />
    </div>
  )
}
