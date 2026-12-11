import { Moon, Sun } from 'lucide-react'
import { useTranslation } from 'react-i18next'
import { NativeSelect } from '@/components/NativeSelect'
import { Button } from '@/components/ui/button'
import { LANGUAGES, type Language } from '@/i18n'
import { QUOTE_CURRENCIES, usePreferences } from '@/lib/preferences'
import { cn } from '@/lib/utils'

const LANGUAGE_LABEL: Record<Language, { short: string; long: string }> = {
  'pt-BR': { short: 'PT', long: 'Português' },
  en: { short: 'EN', long: 'English' },
}

export function LanguageSwitcher({ className }: { className?: string }) {
  const { t, i18n } = useTranslation()
  return (
    <div role="group" aria-label={t('prefs.language')} className={cn('inline-flex rounded-lg border border-border p-0.5', className)}>
      {LANGUAGES.map((lng) => {
        const active = i18n.language === lng
        return (
          <button
            key={lng}
            type="button"
            lang={lng}
            aria-pressed={active}
            title={LANGUAGE_LABEL[lng].long}
            onClick={() => i18n.changeLanguage(lng)}
            className={cn(
              'rounded-md px-2 py-1 text-xs font-semibold outline-none focus-visible:ring-2 focus-visible:ring-ring',
              active ? 'bg-primary text-primary-foreground' : 'text-muted-foreground hover:text-foreground',
            )}
          >
            {LANGUAGE_LABEL[lng].short}
          </button>
        )
      })}
    </div>
  )
}

export function ThemeToggle() {
  const { t } = useTranslation()
  const { theme, setTheme } = usePreferences()
  return (
    <Button
      variant="ghost"
      size="icon"
      aria-label={t('prefs.toggleTheme')}
      title={theme === 'dark' ? t('prefs.themeLight') : t('prefs.themeDark')}
      onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}
    >
      {theme === 'dark' ? <Sun /> : <Moon />}
    </Button>
  )
}

export function CurrencySelect({ className, id }: { className?: string; id?: string }) {
  const { t } = useTranslation()
  const { currency, setCurrency } = usePreferences()
  return (
    <NativeSelect
      id={id}
      aria-label={id ? undefined : t('prefs.currency')}
      value={currency}
      onChange={(event) => setCurrency(event.target.value)}
      className={className}
    >
      {QUOTE_CURRENCIES.map((code) => (
        <option key={code} value={code}>
          {code.toUpperCase()}
        </option>
      ))}
    </NativeSelect>
  )
}
