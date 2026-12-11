# TokenLoupe (frontend)

> Cada token, de perto. · Every token, up close.

Interface web da API Crypto Price Search. Veja o [README principal](../README.md) para a visão geral do projeto.

## Rodando em desenvolvimento

Com a API rodando em `http://localhost:8080`:

```powershell
npm install
npm run dev
```

Acesse **http://localhost:5173**. O Vite encaminha as chamadas de `/api/*` para a API (sem o prefixo `/api`), então não é preciso configurar CORS.

## Scripts

| Comando | O que faz |
|---|---|
| `npm run dev` | Servidor de desenvolvimento com proxy para a API |
| `npm run build` | Checagem de tipos e build de produção em `dist/` |
| `npm run lint` | Lint com oxlint |
| `npm run preview` | Serve o build de produção localmente |

A variável opcional `VITE_API_URL` troca a base das chamadas (padrão: `/api`).

## Estrutura

```
src/
  components/      layout, busca, tabelas e componentes compartilhados
    charts/        gráfico de histórico, rosca de dominância, medidor de medo e ganância
    ui/            componentes base do shadcn/ui
  hooks/queries.ts uma hook do TanStack Query por endpoint, com cache
  i18n/            configuração do i18next e traduções (pt-BR é o padrão, en)
  lib/             cliente HTTP, sessão (JWT), autenticação, preferências, formatação
  pages/           uma página por rota
  types/api.ts     tipos que espelham os DTOs da API
```

## Decisões

- **Idiomas:** português é o padrão. A escolha do usuário fica no `localStorage`. Números, moedas e datas seguem o idioma. As chaves de tradução são tipadas, então uma chave inexistente quebra o build.
- **Sessão:** o JWT fica no `localStorage`. Sair apenas descarta o token, porque a API é stateless. A sessão também termina sozinha quando o token expira ou quando a API responde 401.
- **Limite da CoinGecko:** o plano Demo permite 100 chamadas por minuto. As respostas ficam em cache por 1 a 5 minutos, a busca usa debounce e erros 4xx não geram novas tentativas automáticas.
- **Gráficos:** uma série por gráfico, sem eixo duplo. As cores das séries usam uma paleta categórica validada para daltonismo.
