import { useTranslation } from 'react-i18next'
import { Link } from 'react-router'
import { LoupeMark } from '@/components/Logo'
import { buttonVariants } from '@/components/ui/button'

export function NotFoundPage() {
  const { t } = useTranslation()
  return (
    <div className="grid min-h-dvh place-items-center px-6">
      <div className="max-w-md text-center">
        <LoupeMark className="mx-auto size-20 text-muted-foreground" />
        <h1 className="mt-6 text-4xl">{t('notFound.title')}</h1>
        <p className="mt-3 text-muted-foreground">{t('notFound.text')}</p>
        <Link to="/" className={buttonVariants({ size: 'lg', className: 'mt-8' })}>
          {t('notFound.back')}
        </Link>
      </div>
    </div>
  )
}
