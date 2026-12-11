import { LogOut } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { ErrorState } from '@/components/ErrorState'
import { PageHeader, Panel } from '@/components/Page'
import { CurrencySelect, LanguageSwitcher } from '@/components/Preferences'
import { Segmented } from '@/components/Segmented'
import { Button } from '@/components/ui/button'
import { Skeleton } from '@/components/ui/skeleton'
import { useMe } from '@/hooks/queries'
import { useAuth } from '@/lib/auth'
import { useFormat } from '@/lib/format'
import { usePreferences, type Theme } from '@/lib/preferences'
import { getToken, tokenExpiresAt } from '@/lib/session'

function Row({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div className="flex flex-col gap-1 py-3 sm:flex-row sm:items-center sm:justify-between">
      <dt className="text-sm text-muted-foreground">{label}</dt>
      <dd className="text-sm font-medium">{children}</dd>
    </div>
  )
}

export function ProfilePage() {
  const { t } = useTranslation()
  const { isAuthenticated, logout } = useAuth()
  const { date } = useFormat()
  const { theme, setTheme } = usePreferences()
  const me = useMe(isAuthenticated)
  const token = getToken()
  const expiresAt = token ? tokenExpiresAt(token) : null

  return (
    <div className="max-w-3xl">
      <PageHeader title={t('profile.title')} />
      <div className="space-y-4">
        <Panel title={t('profile.account')}>
          {me.error ? (
            <ErrorState error={me.error} onRetry={() => me.refetch()} />
          ) : me.isPending ? (
            <Skeleton className="h-32 w-full" />
          ) : (
            <div className="flex items-center gap-5">
              <span className="hidden size-16 shrink-0 place-items-center rounded-full border-2 border-brass font-heading text-2xl text-brass uppercase sm:grid" aria-hidden="true">
                {me.data.email[0]}
              </span>
              <dl className="flex-1 divide-y divide-border">
                <Row label={t('profile.email')}>{me.data.email}</Row>
                <Row label={t('profile.id')}><span className="num">{me.data.id}</span></Row>
                <Row label={t('profile.memberSince')}>{date(me.data.createdAt, { dateStyle: 'long' })}</Row>
              </dl>
            </div>
          )}
        </Panel>

        <Panel title={t('profile.preferences')} description={t('profile.preferencesHelp')}>
          <dl className="divide-y divide-border">
            <Row label={t('prefs.language')}><LanguageSwitcher /></Row>
            <Row label={t('prefs.theme')}>
              <Segmented<Theme>
                label={t('prefs.theme')}
                value={theme}
                onChange={setTheme}
                options={[{ value: 'dark', label: t('prefs.themeDark') }, { value: 'light', label: t('prefs.themeLight') }]}
              />
            </Row>
            <Row label={t('prefs.currency')}><CurrencySelect className="w-28" /></Row>
          </dl>
        </Panel>

        <Panel title={t('profile.session')}>
          <p className="text-sm text-muted-foreground">{t('profile.sessionHelp')}</p>
          {expiresAt && (
            <p className="mt-1 text-sm text-muted-foreground">
              {t('profile.sessionExpires', { time: date(expiresAt, { timeStyle: 'short' }) })}
            </p>
          )}
          <Button variant="destructive" size="lg" className="mt-4" onClick={logout}>
            <LogOut /> {t('nav.logout')}
          </Button>
        </Panel>
      </div>
    </div>
  )
}
