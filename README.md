# Alertas de Indicadores BCB

[![CI](https://github.com/KAUAN-KAWASAKI/alertas-indicadores-bcb/actions/workflows/ci.yml/badge.svg)](https://github.com/KAUAN-KAWASAKI/alertas-indicadores-bcb/actions/workflows/ci.yml)

API em Spring Boot que envia alertas por e-mail quando um indicador do Banco Central (Selic, IPCA, dólar) cruza o limite definido pelo usuário. Usa JWT, PostgreSQL, Redis e tarefas agendadas.

O usuário cria uma conta, cadastra regras como "me avise quando o dólar ficar abaixo de R$ 5,40" e recebe um e-mail quando isso acontece. Os valores vêm da [api-indicadores-bcb](https://github.com/KAUAN-KAWASAKI/api-indicadores-bcb), que por sua vez é alimentada todos os dias pelo [pipeline-indicadores-bcb](https://github.com/KAUAN-KAWASAKI/pipeline-indicadores-bcb). Juntos, os três projetos formam uma cadeia completa: coletar, expor e avisar.

```
Banco Central → pipeline (Python) → MySQL → api-indicadores-bcb (Java)
                                                   │
                                                   ▼
                     usuário ⇄ esta API (JWT) ── Redis (cache)
                                   │
                              PostgreSQL ── verificação agendada ── e-mail
```

## Tecnologias

- Java 25 e Spring Boot 4
- Spring Security com JWT (OAuth2 Resource Server) e senhas com BCrypt
- Spring Data JPA, PostgreSQL e migrações com Flyway
- Redis como cache do último valor de cada indicador
- `@Scheduled` e GitHub Actions para verificar os alertas
- Spring Mail (Mailpit no ambiente local, Brevo em produção)
- Testes com JUnit 5, Mockito, MockMvc e Testcontainers
- Swagger (springdoc-openapi), Docker e CI no GitHub Actions

## Como o alerta funciona

1. A cada hora (e também quando o GitHub Actions chama `POST /verificacoes`), a API busca os alertas ativos.
2. Os alertas são agrupados por série, para consultar cada indicador **uma vez só**. O valor fica 30 minutos no Redis.
3. Para cada alerta, a condição é testada: `ACIMA` significa valor maior que o limite, e `ABAIXO` significa valor menor que o limite.
4. O e-mail só é enviado quando o valor **cruza** o limite. Enquanto o valor continua do mesmo lado, o alerta fica marcado como `disparado` e não manda e-mail de novo. Quando o valor volta, o alerta é "rearmado".
5. Cada envio fica guardado no histórico (`GET /alertas/{id}/disparos`). Se o e-mail falhar, o alerta não é marcado e a próxima verificação tenta de novo.

## Endpoints

| Método | Rota | Token? | Descrição |
|---|---|---|---|
| POST | `/auth/cadastro` | não | Cria a conta |
| POST | `/auth/login` | não | Devolve o token JWT (válido por 2 horas) |
| GET | `/auth/eu` | sim | Dados da conta logada |
| GET | `/alertas` | sim | Lista os seus alertas |
| POST | `/alertas` | sim | Cria um alerta (máximo de 10 por conta) |
| GET | `/alertas/{id}` | sim | Detalhe de um alerta |
| PUT | `/alertas/{id}` | sim | Altera um alerta (e o rearma) |
| DELETE | `/alertas/{id}` | sim | Exclui um alerta |
| GET | `/alertas/{id}/disparos` | sim | Histórico de e-mails enviados |
| GET | `/indicadores/{serie}/atual` | sim | Valor atual de uma série (passa pelo cache) |

Séries: `selic`, `ipca` e `dolar`. Cada usuário só enxerga os próprios alertas: o alerta de outra pessoa responde `404`, como se não existisse.

### Exemplo

```bash
# 1. Criar conta
curl -X POST localhost:8080/auth/cadastro -H "Content-Type: application/json" \
  -d '{"nome": "Kauan", "email": "kauan@exemplo.com", "senha": "senha-segura-123"}'

# 2. Login (copie o "token" da resposta)
curl -X POST localhost:8080/auth/login -H "Content-Type: application/json" \
  -d '{"email": "kauan@exemplo.com", "senha": "senha-segura-123"}'

# 3. Criar alerta
curl -X POST localhost:8080/alertas -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"serie": "dolar", "condicao": "ABAIXO", "limite": 5.40}'
```

Resposta do passo 3:

```json
{
  "id": 1,
  "serie": "dolar",
  "condicao": "ABAIXO",
  "limite": 5.40,
  "ativo": true,
  "disparado": false,
  "ultimoValor": null,
  "ultimaVerificacao": null,
  "criadoEm": "2026-11-28T15:01:49.530Z"
}
```

Erros seguem o formato [Problem Details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457): `400` para dados inválidos (com os campos em `erros`), `401` para token ausente ou login errado, `404` para alerta inexistente ou de outra pessoa, `409` para e-mail já cadastrado e `422` para o limite de alertas.

## Rodando localmente

Pré-requisitos: Java 25 e Docker.

```bash
docker compose up -d      # Postgres, Redis e Mailpit
./mvnw spring-boot:run    # ou rode pelo IntelliJ
```

- Swagger: http://localhost:8080 (faça o login, copie o token e clique em **Authorize**)
- E-mails enviados: http://localhost:8025 (Mailpit)
- Para disparar uma verificação na hora, sem esperar a hora cheia, suba a API com `CRON_TOKEN=qualquer-coisa` e rode:
  `curl -X POST localhost:8080/verificacoes -H "X-Cron-Token: qualquer-coisa"`

## Testes

```bash
./mvnw test
```

São 19 testes: os unitários cobrem a regra de disparo (cruzar, não repetir, rearmar, falha de e-mail e API fora do ar), e os de integração sobem um PostgreSQL real com Testcontainers para testar cadastro, login, JWT, o isolamento entre usuários e a verificação. Precisa do Docker aberto.

## Variáveis de ambiente

| Variável | Para quê |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL |
| `REDIS_URL` | Redis (ex.: `rediss://default:senha@host:6379`) |
| `JWT_SECRET` | Chave para assinar os tokens (mínimo de 32 caracteres) |
| `CRON_TOKEN` | Senha do `POST /verificacoes` |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_STARTTLS`, `MAIL_FROM` | Envio de e-mail (SMTP) |
| `INDICADORES_API_URL` | De onde vêm os valores (padrão: a api-indicadores-bcb no Render) |

## Deploy

Tudo no plano gratuito: API no **Render** (Docker, veja `render.yaml`), PostgreSQL no **Neon**, Redis no **Upstash** e e-mail pelo **Brevo**.

Como o Render gratuito desliga a API depois de 15 minutos sem acesso, o workflow [`verificar.yml`](.github/workflows/verificar.yml) chama `POST /verificacoes` a cada 3 horas. Para ele funcionar, configure no repositório a variável `API_URL` e o secret `CRON_TOKEN` (o mesmo valor usado no Render).

## Limitações conhecidas

- O e-mail do cadastro não é confirmado. Por isso existe o limite de 10 alertas por conta, e cada alerta manda no máximo um e-mail cada vez que o valor cruza o limite.
- No plano gratuito, a primeira requisição depois de um tempo parado pode levar cerca de 1 minuto.

## Licença

[MIT](LICENSE)
