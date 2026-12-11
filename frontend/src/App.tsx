import { lazy, Suspense } from 'react'
import { Route, Routes } from 'react-router'
import { AppLayout } from '@/components/AppLayout'
import { GuestOnly, RequireAuth } from '@/components/RouteGuards'
import { Skeleton } from '@/components/ui/skeleton'
import { LoginPage } from '@/pages/LoginPage'
import { NotFoundPage } from '@/pages/NotFoundPage'
import { RegisterPage } from '@/pages/RegisterPage'

// Paginas com graficos (Recharts) sao carregadas sob demanda
const page = <K extends string>(load: () => Promise<Record<K, React.ComponentType>>, name: K) =>
  lazy(() => load().then((module) => ({ default: module[name] })))

const AboutPage = page(() => import('@/pages/AboutPage'), 'AboutPage')
const CoinPage = page(() => import('@/pages/CoinPage'), 'CoinPage')
const ConverterPage = page(() => import('@/pages/ConverterPage'), 'ConverterPage')
const DashboardPage = page(() => import('@/pages/DashboardPage'), 'DashboardPage')
const MarketsPage = page(() => import('@/pages/MarketsPage'), 'MarketsPage')
const ProfilePage = page(() => import('@/pages/ProfilePage'), 'ProfilePage')
const TrendingPage = page(() => import('@/pages/TrendingPage'), 'TrendingPage')

function PageFallback() {
  return (
    <div className="space-y-4" aria-busy="true">
      <Skeleton className="h-10 w-64" />
      <Skeleton className="h-80 w-full" />
    </div>
  )
}

export default function App() {
  return (
    <Suspense fallback={<div className="p-6"><PageFallback /></div>}>
      <Routes>
        <Route element={<GuestOnly />}>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
        </Route>

        <Route path="/about" element={<AboutPage />} />

        <Route element={<RequireAuth />}>
          <Route element={<AppLayout />}>
            <Route index element={<DashboardPage />} />
            <Route path="/markets" element={<MarketsPage />} />
            <Route path="/coins/:coinId" element={<CoinPage />} />
            <Route path="/trending" element={<TrendingPage />} />
            <Route path="/converter" element={<ConverterPage />} />
            <Route path="/profile" element={<ProfilePage />} />
          </Route>
        </Route>

        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </Suspense>
  )
}
