import { zodResolver } from '@hookform/resolvers/zod'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useTranslation } from 'react-i18next'
import { Link, useNavigate } from 'react-router'
import { toast } from 'sonner'
import { AuthLayout } from '@/components/AuthLayout'
import { FormField } from '@/components/FormField'
import { PasswordInput } from '@/components/PasswordInput'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { ApiError } from '@/lib/api'
import { useAuth } from '@/lib/auth'
import { errorKey } from '@/lib/errors'
import { registerSchema, type RegisterForm } from '@/lib/schemas'

export function RegisterPage() {
  const { t } = useTranslation()
  const { register: createAccount } = useAuth()
  const navigate = useNavigate()
  const [formError, setFormError] = useState<string | null>(null)
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
  })

  const onSubmit = handleSubmit(async ({ email, password }) => {
    setFormError(null)
    try {
      await createAccount(email, password)
      toast.success(t('auth.welcome'))
      navigate('/', { replace: true })
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) {
        setError('email', { message: 'errors.emailTaken' })
      } else if (error instanceof ApiError && error.status === 400 && error.problem?.errors) {
        // Erros de validacao do servidor ja vem no idioma do Accept-Language
        const serverErrors = error.problem.errors
        setFormError(Object.values(serverErrors).join(' '))
      } else {
        setFormError(t(errorKey(error)))
      }
    }
  })

  const message = (key?: string) => (key ? t(key as 'validation.emailRequired') : undefined)

  return (
    <AuthLayout>
      <h1 className="text-3xl">{t('auth.registerTitle')}</h1>
      <p className="mt-2 text-sm text-muted-foreground">{t('auth.registerSubtitle')}</p>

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
        <FormField id="password" label={t('auth.password')} hint={t('auth.passwordHint')} error={message(errors.password?.message)}>
          <PasswordInput
            id="password"
            autoComplete="new-password"
            aria-invalid={!!errors.password}
            aria-describedby={errors.password ? 'password-error' : 'password-hint'}
            {...register('password')}
          />
        </FormField>
        <FormField id="confirmPassword" label={t('auth.confirmPassword')} error={message(errors.confirmPassword?.message)}>
          <PasswordInput
            id="confirmPassword"
            autoComplete="new-password"
            aria-invalid={!!errors.confirmPassword}
            aria-describedby={errors.confirmPassword ? 'confirmPassword-error' : undefined}
            {...register('confirmPassword')}
          />
        </FormField>

        {formError && (
          <p role="alert" className="rounded-lg border border-destructive/30 bg-destructive/5 px-3 py-2 text-sm">{formError}</p>
        )}

        <Button type="submit" size="lg" className="h-10 w-full" disabled={isSubmitting}>
          {isSubmitting ? t('auth.registerSubmitting') : t('auth.registerSubmit')}
        </Button>
      </form>

      <p className="mt-6 text-sm text-muted-foreground">
        {t('auth.hasAccount')}{' '}
        <Link to="/login" className="font-medium text-primary underline-offset-4 hover:underline">
          {t('auth.signIn')}
        </Link>
      </p>
    </AuthLayout>
  )
}
