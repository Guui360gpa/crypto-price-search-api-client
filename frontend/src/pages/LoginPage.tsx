import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useTranslation } from 'react-i18next'
import { Link, useLocation, useNavigate } from 'react-router'
import { toast } from 'sonner'
import { AuthLayout } from '@/components/AuthLayout'
import { FormField } from '@/components/FormField'
import { PasswordInput } from '@/components/PasswordInput'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { ApiError } from '@/lib/api'
import { useAuth } from '@/lib/auth'
import { errorKey } from '@/lib/errors'
import { loginSchema, type LoginForm } from '@/lib/schemas'

export function LoginPage() {
  const { t } = useTranslation()
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [formError, setFormError] = useState<string | null>(null)
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
  })

  const onSubmit = handleSubmit(async ({ email, password }) => {
    setFormError(null)
    try {
      await login(email, password)
      toast.success(t('auth.welcome'))
      const from = (location.state as { from?: string } | null)?.from
      navigate(from && from !== '/login' ? from : '/', { replace: true })
    } catch (error) {
      setFormError(error instanceof ApiError && error.status === 401 ? t('errors.invalidCredentials') : t(errorKey(error)))
    }
  })

  const message = (key?: string) => (key ? t(key as 'validation.emailRequired') : undefined)

  return (
    <AuthLayout>
      <h1 className="text-3xl">{t('auth.loginTitle')}</h1>
      <p className="mt-2 text-sm text-muted-foreground">{t('auth.loginSubtitle')}</p>

      <form onSubmit={onSubmit} noValidate className="mt-8 space-y-5">
        <FormField id="email" label={t('auth.email')} error={message(errors.email?.message)}>
          <Input
            id="email"
            type="email"
            autoComplete="email"
            className="h-10"
            aria-invalid={!!errors.email}
            aria-describedby={errors.email ? 'email-error' : undefined}
            {...register('email')}
          />
        </FormField>
        <FormField id="password" label={t('auth.password')} error={message(errors.password?.message)}>
          <PasswordInput
            id="password"
            autoComplete="current-password"
            aria-invalid={!!errors.password}
            aria-describedby={errors.password ? 'password-error' : undefined}
            {...register('password')}
          />
        </FormField>

        {formError && (
          <p role="alert" className="rounded-lg border border-destructive/30 bg-destructive/5 px-3 py-2 text-sm">{formError}</p>
        )}

        <Button type="submit" size="lg" className="h-10 w-full" disabled={isSubmitting}>
          {isSubmitting ? t('auth.loginSubmitting') : t('auth.loginSubmit')}
        </Button>
      </form>

      <p className="mt-6 text-sm text-muted-foreground">
        {t('auth.noAccount')}{' '}
        <Link to="/register" className="font-medium text-primary underline-offset-4 hover:underline">
          {t('auth.createOne')}
        </Link>
      </p>
    </AuthLayout>
  )
}
