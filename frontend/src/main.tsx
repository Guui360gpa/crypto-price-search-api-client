import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import { Toaster } from 'sonner'
import App from '@/App'
import '@/i18n'
import { ApiError } from '@/lib/api'
import { AuthProvider } from '@/lib/auth'
import { PreferencesProvider, usePreferences } from '@/lib/preferences'
import './index.css'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      // Erros do cliente (4xx) e limite de chamadas nao melhoram com nova tentativa;
      // so tenta de novo uma vez quando a CoinGecko esta instavel.
      retry: (failureCount, error) =>
        failureCount < 1 && error instanceof ApiError && (error.status === 0 || error.status >= 500),
    },
  },
})

function ThemedToaster() {
  const { theme } = usePreferences()
  return <Toaster theme={theme} position="top-right" richColors closeButton />
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <PreferencesProvider>
          <AuthProvider>
            <App />
            <ThemedToaster />
          </AuthProvider>
        </PreferencesProvider>
      </BrowserRouter>
    </QueryClientProvider>
  </StrictMode>,
)
