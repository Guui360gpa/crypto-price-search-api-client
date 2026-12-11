# Crypto Price Search

API REST para consulta de dados de criptomoedas, integrada à [API CoinGecko](https://docs.coingecko.com/) (plano Demo), com cadastro e login próprios usando JWT.

Projeto de portfólio e aprendizado com Java e Spring Boot.

O projeto inclui o **TokenLoupe** (*Cada token, de perto.*), um frontend em React com dashboard, gráficos, páginas de mercado e um conversor, em português e inglês. Veja [Frontend (TokenLoupe)](#frontend-tokenloupe).

## Tecnologias

| Área | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation) |
| Banco de dados | MySQL + Flyway |
| Autenticação | JWT (jjwt, HS256) + BCrypt |
| Cliente HTTP | `RestClient` |
| Cache | Spring Cache + Caffeine |
| Documentação | Springdoc OpenAPI / Swagger UI |
| Testes | JUnit 5, Mockito, MockMvc, H2 (em memória) |
| Build | Maven Wrapper |
| Contêineres | Docker Compose (MySQL 8.4, API, Nginx) |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS 4, shadcn/ui, TanStack Query, Recharts, react-i18next |

## Arquitetura

```
controller  →  service  →  client/coingecko  →  API CoinGecko
                  ↓
              repository  →  MySQL (usuários)
```

- **controller**: endpoints REST e validação de entrada.
- **service**: regras de negócio (cadastro, login, normalização de parâmetros).
- **client/coingecko**: única camada que conhece a CoinGecko. Lê as respostas no formato dela (snake_case) e as converte para os DTOs da API (camelCase). Também traduz os erros HTTP da CoinGecko para exceções da aplicação.
- **handler**: tratamento centralizado de erros no formato `ProblemDetail` (RFC 9457).
- **security**: filtro JWT e resposta 401 para requisições sem token válido.

## Como executar com Docker

O jeito mais rápido: sobe o MySQL, a API e o frontend com um comando. Só precisa do Docker e do `.env` preenchido (passo 2 abaixo); não precisa de Java, Node nem MySQL instalados.

```powershell
docker compose up -d --build
```

| Serviço | Endereço |
|---|---|
| Site (TokenLoupe) | http://localhost:3000 |
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |

- **mysql**: MySQL 8.4 com o banco `crypto_price_search`; os dados ficam no volume `mysql-data`. A porta não é publicada, para não conflitar com um MySQL local.
- **api**: a aplicação Spring Boot. Só sobe depois que o MySQL está pronto; o Flyway cria as tabelas.
- **web**: o Nginx serve o frontend e encaminha `/api/*` para a API (mesma origem, sem CORS).

No Docker, a API usa o usuário `tokenloupe` com a senha de `CRYPTO_DB_PASSWORD` (a imagem do MySQL não aceita `root` como usuário da aplicação). O `CRYPTO_DB_USER` do `.env` vale só para rodar fora do Docker. Variáveis opcionais: `MYSQL_ROOT_PASSWORD` (padrão: a mesma de `CRYPTO_DB_PASSWORD`), `WEB_PORT` (padrão 3000) e `API_PORT` (padrão 8080).

| Comando | O que faz |
|---|---|
| `docker compose logs -f api` | Acompanha os logs da API |
| `docker compose down` | Para tudo e mantém os dados do banco |
| `docker compose down -v` | Para tudo e **apaga** o banco |
| `docker compose exec mysql mysql -u tokenloupe -p crypto_price_search` | Abre o MySQL do contêiner |

## Como executar sem Docker

### Pré-requisitos

- Java 21
- MySQL rodando em `localhost:3306`
- Uma chave da API CoinGecko (plano Demo)

### 1. Criar o banco

```sql
CREATE DATABASE crypto_price_search;
```

As tabelas são criadas automaticamente pelo Flyway na primeira execução.

### 2. Configurar as variáveis de ambiente

Copie o `.env.example` para `.env` na raiz do projeto e preencha os valores:

| Variável | Descrição |
|---|---|
| `COIN_GECKO_API_TOKEN` | Chave da API CoinGecko (plano Demo) |
| `CRYPTO_DB_USER` | Usuário do MySQL |
| `CRYPTO_DB_PASSWORD` | Senha do MySQL |
| `JWT_SECRET` | Chave do JWT em Base64, com pelo menos 32 bytes (o `.env.example` mostra como gerar) |

O `.env` é ignorado pelo Git e nunca deve ser versionado.

### 3. Rodar a aplicação

```powershell
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`.

### 4. Swagger UI

Acesse **http://localhost:8080/swagger-ui.html**. Para chamar os endpoints protegidos:

1. Faça `POST /auth/register` e depois `POST /auth/login`.
2. Copie o `token` da resposta do login.
3. Clique em **Authorize** e cole o token (sem o prefixo `Bearer`).

## Testes

```powershell
.\mvnw.cmd test
```

Os testes não dependem de MySQL, do `.env` nem da CoinGecko real: usam H2 em memória e respostas simuladas da CoinGecko.

## Endpoints

### Autenticação (públicos)

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/auth/register` | Cadastra um usuário. Corpo: `{"email": "...", "password": "..."}`. Retorna `201`. |
| `POST` | `/auth/login` | Retorna `{"token": "..."}`. O token expira em 1 hora. |

Regras de cadastro: e-mail válido com até 255 caracteres; senha de 8 a 72 caracteres (e no máximo 72 bytes, limite do BCrypt).

### Usuário (exige `Authorization: Bearer <token>`)

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/users/me` | Dados do usuário autenticado: `id`, `email` e `createdAt`. Retorna `401` se a conta do token não existir mais. |

O logout é feito no cliente, descartando o token. Como o JWT é stateless, o token continua válido até expirar (1 hora).

### Criptomoedas (exigem `Authorization: Bearer <token>`)

Todas as rotas ficam sob `/crypto/prices`.

| Rota | Descrição | Parâmetros |
|---|---|---|
| `GET /coin/{coinId}` | Preço atual de uma moeda | `currency` (padrão `usd`) |
| `GET /markets` | Listagem paginada de moedas com dados de mercado | `currency` (padrão `usd`), `order` (padrão `MARKET_CAP_DESC`), `page` (começa em 0), `size` (padrão 10, máximo 250) |
| `GET /search` | Busca moedas por texto | `query` (obrigatório) |
| `GET /coin/details/{coinId}` | Detalhes da moeda, com preço e market cap em todas as moedas de cotação | — |
| `GET /{coinId}/market-chart` | Histórico de preço, market cap e volume | `currency` (obrigatório), `days` (1 a 365), `interval` (`DAILY` ou `HOURLY`, opcional), `precision` (0 a 18, opcional) |
| `GET /{coinId}/market-chart/range` | Histórico em um intervalo de datas | `currency` (obrigatório), `from` e `to` (UNIX timestamp em segundos, `from < to`), `interval`, `precision` |
| `GET /trending` | Moedas mais buscadas nas últimas 24 horas | — |
| `GET /global` | Indicadores gerais do mercado e índice Fear & Greed | — |
| `GET /exchange-rates` | Cotação de moedas fiduciárias, criptomoedas e commodities em relação ao BTC | — |

Valores de `order`: `MARKET_CAP_ASC`, `MARKET_CAP_DESC`, `VOLUME_ASC`, `VOLUME_DESC`, `ID_ASC`, `ID_DESC`.

O `coinId` é o identificador da CoinGecko (por exemplo, `bitcoin`, `ethereum`). Use `/search` para descobri-lo.

### Exemplo

```http
GET /crypto/prices/coin/bitcoin?currency=brl
Authorization: Bearer <token>
```

```json
{
  "coinId": "bitcoin",
  "currency": "brl",
  "price": 350000.10
}
```

## Frontend (TokenLoupe)

O frontend fica em [`frontend/`](frontend/README.md). Com a API rodando:

```powershell
cd frontend
npm install
npm run dev
```

Acesse **http://localhost:5173**. Em desenvolvimento, o Vite encaminha `/api/*` para `http://localhost:8080`.

| Rota | Página | Endpoints usados |
|---|---|---|
| `/login`, `/register` | Login e cadastro | `/auth/login`, `/auth/register` |
| `/` | Painel: capitalização, volume, dominância, medo e ganância, Bitcoin em 30 dias, maiores moedas e em alta | `/global`, `/markets`, `/{id}/market-chart`, `/trending` |
| `/markets` | Lista paginada com ordenação e moeda de cotação | `/markets` |
| `/coins/:id` | Detalhe da moeda com gráfico de preço, capitalização e volume (24h a 1 ano, ou um intervalo de datas) | `/coin/{id}`, `/coin/details/{id}`, `/{id}/market-chart`, `/{id}/market-chart/range` |
| Busca no cabeçalho | Busca de moedas com sugestões | `/search` |
| `/trending` | Moedas mais buscadas | `/trending` |
| `/converter` | Conversor entre fiat, cripto e commodities | `/exchange-rates` |
| `/profile` | Dados da conta, preferências e logout | `/users/me` |
| `/about` | Quem somos (pública) | — |

## Erros

Os erros seguem o formato `ProblemDetail` (`application/problem+json`):

```json
{
  "title": "Validation failed",
  "status": 400,
  "detail": "The request contains invalid fields",
  "errors": {
    "rangeValid": "from must be before to"
  }
}
```

Em erros de validação, o campo `errors` indica cada campo inválido. As mensagens padrão do Bean Validation seguem o idioma da requisição (`Accept-Language`).

| Status | Quando |
|---|---|
| `400` | Parâmetro ausente, inválido ou rejeitado pela CoinGecko |
| `401` | Token ausente, inválido ou expirado; ou e-mail/senha incorretos no login |
| `404` | Moeda não encontrada |
| `409` | E-mail já cadastrado |
| `429` | Limite de requisições da CoinGecko atingido |
| `503` | CoinGecko indisponível, lenta (timeout de 5 s para conectar e 10 s para responder) ou com resposta inesperada |

## Limites do plano Demo da CoinGecko

- 100 chamadas por minuto. Toda chamada conta, inclusive as que retornam erro; por isso a API valida os parâmetros antes de chamar a CoinGecko.
- Histórico limitado aos últimos 365 dias.
- A aplicação não faz novas tentativas automáticas.

## Cache

As respostas da CoinGecko ficam em um cache em memória (Spring Cache com Caffeine). Sem ele, cada visitante gera chamadas próprias e todos dividem a mesma cota do plano Demo. Com ele, o consumo depende do tempo, e não do número de usuários: cada consulta distinta (mesma rota e mesmos parâmetros) chega à CoinGecko no máximo uma vez por TTL.

| Cache | Rotas | TTL |
|---|---|---|
| `price`, `markets`, `coin-details`, `global` | `/coin/{coinId}`, `/markets`, `/coin/details/{coinId}`, `/global` | 1 min |
| `market-chart`, `trending`, `exchange-rates` | `/{coinId}/market-chart`, `/trending`, `/exchange-rates` | 5 min |
| `market-chart-range`, `search` | `/{coinId}/market-chart/range`, `/search` | 10 min |

- **Erros não entram no cache:** uma falha passageira da CoinGecko não fica presa até o TTL expirar.
- **Requisições simultâneas** pela mesma chave geram uma única chamada; as demais esperam o resultado (`sync = true`).
- Cada cache guarda no máximo 500 entradas (`crypto.cache.max-size`).
- Os TTLs ficam em `application.properties` (`crypto.cache.ttl.*`). Nos testes o cache fica desligado (`spring.cache.type=none`), exceto no `CryptoPriceCacheTest`.
- O cache é local a cada instância da API. Com várias instâncias, cada uma teria o seu; nesse caso, um cache compartilhado como o Redis seria o próximo passo.

Consulte a [documentação oficial](https://docs.coingecko.com/) para os limites atuais.
