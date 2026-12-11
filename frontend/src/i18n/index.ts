import i18n from 'i18next'
import LanguageDetector from 'i18next-browser-languagedetector'
import { initReactI18next } from 'react-i18next'
import en from './locales/en.json'
import ptBR from './locales/pt-BR.json'

export const LANGUAGES = ['pt-BR', 'en'] as const
export type Language = (typeof LANGUAGES)[number]

i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources: { 'pt-BR': { translation: ptBR }, en: { translation: en } },
    // Portugues e o idioma principal: so muda se o usuario escolher ingles
    fallbackLng: 'pt-BR',
    supportedLngs: LANGUAGES,
    load: 'currentOnly',
    detection: {
      order: ['localStorage'],
      lookupLocalStorage: 'tokenloupe.language',
      caches: ['localStorage'],
    },
    interpolation: { escapeValue: false },
  })

const syncHtmlLang = (lng: string) => {
  document.documentElement.lang = lng
}
syncHtmlLang(i18n.language)
i18n.on('languageChanged', syncHtmlLang)

export default i18n
