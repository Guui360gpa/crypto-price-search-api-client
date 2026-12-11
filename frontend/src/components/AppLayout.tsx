import { ArrowLeftRight, CircleUserRound, Flame, Gem, LayoutDashboard, LineChart, LogOut, Menu, X } from 'lucide-react'
import { Suspense, useEffect, useState, type ReactNode } from 'react'
import { Skeleton } from '@/components/ui/skeleton'
import { useTranslation } from 'react-i18next'
import { NavLink, Outlet } from 'react-router'
import { CoinSearch } from '@/components/CoinSearch'
import { Footer } from '@/components/Footer'
import { Logo } from '@/components/Logo'
import { CurrencySelect, LanguageSwitcher, ThemeToggle } from '@/components/Preferences'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/lib/auth'
import { cn } from '@/lib/utils'

function SideNav({ onNavigate }: { onNavigate?: () => void }) {
  const { t } = useTranslation()
  const { logout } = useAuth()

  const items = [
    { to: '/', label: t('nav.dashboard'), icon: LayoutDashboard, end: true },
    { to: '/markets', label: t('nav.markets'), icon: LineChart },
    { to: '/trending', label: t('nav.trending'), icon: Flame },
    { to: '/converter', label: t('nav.converter'), icon: ArrowLeftRight },
  ]
  const secondary = [
    { to: '/profile', label: t('nav.profile'), icon: CircleUserRound },
    { to: '/about', label: t('nav.about'), icon: Gem },
  ]

  const link = ({ isActive }: { isActive: boolean }) =>
    cn(
      'flex items-center gap-3 rounded-lg px-3 py-2 text-sm outline-none transition-colors focus-visible:ring-2 focus-visible:ring-ring',
      isActive ? 'bg-accent font-medium text-foreground' : 'text-muted-foreground hover:bg-accent/60 hover:text-foreground',
    )

  const render = (list: typeof items) =>
    list.map(({ to, label, icon: Icon, end }) => (
      <NavLink key={to} to={to} end={end} className={link} onClick={onNavigate}>
        {({ isActive }) => (
          <>
            <Icon className={cn('size-4', isActive && 'text-brass')} aria-hidden="true" />
            {label}
          </>
        )}
      </NavLink>
    ))

  return (
    <nav className="flex flex-1 flex-col gap-1">
      {render(items)}
      <div className="mt-auto flex flex-col gap-1 border-t border-border pt-3">
        {render(secondary)}
        <button
          type="button"
          onClick={logout}
          className="flex items-center gap-3 rounded-lg px-3 py-2 text-sm text-muted-foreground outline-none hover:bg-accent/60 hover:text-foreground focus-visible:ring-2 focus-visible:ring-ring"
        >
          <LogOut className="size-4" aria-hidden="true" />
          {t('nav.logout')}
        </button>
      </div>
    </nav>
  )
}

export function AppLayout({ children }: { children?: ReactNode }) {
  const { t } = useTranslation()
  const [menuOpen, setMenuOpen] = useState(false)

  useEffect(() => {
    if (!menuOpen) return
    const onKey = (event: KeyboardEvent) => event.key === 'Escape' && setMenuOpen(false)
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [menuOpen])

  return (
    <div className="min-h-dvh lg:grid lg:grid-cols-[15rem_1fr]">
      <aside className="sticky top-0 hidden h-dvh flex-col gap-6 border-r border-border px-4 py-5 lg:flex">
        <NavLink to="/" aria-label="TokenLoupe" className="px-2">
          <Logo />
        </NavLink>
        <SideNav />
      </aside>

      {menuOpen && (
        <div className="fixed inset-0 z-50 lg:hidden" role="dialog" aria-modal="true" aria-label={t('nav.openMenu')}>
          <div className="absolute inset-0 bg-black/50" onClick={() => setMenuOpen(false)} />
          <div className="absolute inset-y-0 left-0 flex w-72 flex-col gap-6 border-r border-border bg-background px-4 py-5">
            <div className="flex items-center justify-between px-2">
              <Logo />
              <Button variant="ghost" size="icon" aria-label={t('nav.closeMenu')} onClick={() => setMenuOpen(false)}>
                <X />
              </Button>
            </div>
            <SideNav onNavigate={() => setMenuOpen(false)} />
          </div>
        </div>
      )}

      <div className="flex min-w-0 flex-col">
        <header className="sticky top-0 z-40 flex items-center gap-3 border-b border-border bg-background/85 px-4 py-3 backdrop-blur sm:px-6">
          <Button variant="ghost" size="icon" className="lg:hidden" aria-label={t('nav.openMenu')} onClick={() => setMenuOpen(true)}>
            <Menu />
          </Button>
          <NavLink to="/" className="lg:hidden" aria-label="TokenLoupe">
            <Logo compact />
          </NavLink>
          <CoinSearch />
          <div className="ml-auto flex items-center gap-2">
            <CurrencySelect className="hidden w-24 sm:inline-flex" />
            <LanguageSwitcher />
            <ThemeToggle />
          </div>
        </header>
        <main className="flex-1 px-4 py-6 sm:px-6 lg:px-8">
          {/* Suspense aqui mantem menu e cabecalho visiveis enquanto a pagina carrega */}
          <Suspense fallback={<Skeleton className="h-96 w-full" />}>{children ?? <Outlet />}</Suspense>
        </main>
        <Footer className="mx-4 sm:mx-6 lg:mx-8" />
      </div>
    </div>
  )
}
