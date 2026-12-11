import { ApiError } from '@/lib/api'

type ErrorKey =
  | 'errors.network'
  | 'errors.unauthorized'
  | 'errors.notFound'
  | 'errors.badRequest'
  | 'errors.rateLimit'
  | 'errors.unavailable'
  | 'errors.generic'

// Mensagem traduzida para cada status que o backend devolve
export function errorKey(error: unknown): ErrorKey {
  if (!(error instanceof ApiError)) return 'errors.generic'
  switch (error.status) {
    case 0: return 'errors.network'
    case 400: return 'errors.badRequest'
    case 401: return 'errors.unauthorized'
    case 404: return 'errors.notFound'
    case 429: return 'errors.rateLimit'
    case 502:
    case 503:
    case 504: return 'errors.unavailable'
    default: return 'errors.generic'
  }
}
