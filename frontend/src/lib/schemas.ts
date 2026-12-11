import { z } from 'zod'

// Mesmas regras do RegisterRequest no backend. As mensagens sao chaves de traducao.
const email = z
  .string()
  .trim()
  .min(1, 'validation.emailRequired')
  .max(255, 'validation.emailTooLong')
  .pipe(z.email('validation.emailInvalid'))

export const loginSchema = z.object({
  email,
  password: z.string().min(1, 'validation.passwordRequired'),
})

export const registerSchema = z
  .object({
    email,
    password: z
      .string()
      .min(8, 'validation.passwordMin')
      .max(72, 'validation.passwordMax')
      // BCrypt so considera 72 bytes: caracteres acentuados ocupam 2 bytes
      .refine((value) => new TextEncoder().encode(value).length <= 72, 'validation.passwordBytes'),
    confirmPassword: z.string(),
  })
  .refine((data) => data.password === data.confirmPassword, {
    path: ['confirmPassword'],
    message: 'validation.passwordMismatch',
  })

export type LoginForm = z.infer<typeof loginSchema>
export type RegisterForm = z.infer<typeof registerSchema>
