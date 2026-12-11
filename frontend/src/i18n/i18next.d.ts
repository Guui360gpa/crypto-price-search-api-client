import 'i18next'
import type ptBR from './locales/pt-BR.json'

// Chaves de traducao tipadas: um t('chave.errada') falha no build
declare module 'i18next' {
  interface CustomTypeOptions {
    resources: { translation: typeof ptBR }
  }
}
