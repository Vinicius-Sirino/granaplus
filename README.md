# Grana+ API

API REST para gestão financeira pessoal, com lançamento manual de transações. O projeto **não possui integração bancária nem processamento de pagamentos**: o usuário registra suas receitas, despesas, categorias e metas.

> **Status:** Fase 1 concluída — base funcional rodando com H2 em memória. A autenticação com JWT e a migração para PostgreSQL estão previstas para as próximas fases.

---

## Funcionalidades da Fase 1

- Cadastro inicial automático de usuário de teste, categorias, transações e meta
- Listagem e criação de categorias
- Listagem, criação, edição e exclusão de transações
- Filtro de transações por mês/ano
- Dashboard financeiro calculado em tempo real
- Validação de dados com Jakarta Validation
- Tratamento global de erros com `@RestControllerAdvice`
- H2 Console habilitado para desenvolvimento local
- CORS liberado para testes com frontend local
- Senhas com hash BCrypt

---

## Stack

| Tecnologia | Versão |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2.0 |
| Spring Security | 7.2.x |
| Spring Data JPA / Hibernate | 7.4.x |
| H2 Database | 2.5.x |
| Maven Wrapper | 3.10.2 |
| Lombok | 1.18.x |

---

## Recursos e Ferramentas

As tecnologias e ferramentas previstas para o desenvolvimento do Grana+ foram selecionadas considerando eficiência, custo zero de licenciamento e familiaridade da equipe:

- **Frontend:** HTML5, CSS3 e JavaScript puro, priorizando leveza, responsividade para computadores e tablets e conformidade com as diretrizes de acessibilidade WCAG 2.1 AA. *(previsto — ainda não implementado)*
- **Backend:** Java com Spring Boot, responsável pela arquitetura da API, regras de negócio, autenticação e criptografia de senhas (hashing). *(Fase 1 implementada; autenticação com JWT prevista para a Fase 2)*
- **Banco de Dados:** PostgreSQL, previsto para o armazenamento relacional e seguro de usuários, transações, categorias e metas financeiras. *(Fase 1 usa H2 em memória para validação local; migração prevista)*
- **Segurança:** Protocolo HTTPS para criptografia em trânsito e hashing padrão da indústria para proteção de credenciais em repouso. *(BCrypt já implementado; HTTPS será configurado no ambiente de produção)*
- **Controle de Versão:** Git e GitHub para versionamento colaborativo do código-fonte. *(em uso)*

---

## Arquitetura

O código está organizado em camadas dentro do pacote `com.granaplus.api`:

```text
src/main/java/com/granaplus/api
├── config          # Segurança, CORS e seed de dados
├── controller      # Endpoints REST
├── dto             # Requests e Responses (records)
├── exception       # Exceções e tratamento global
├── model           # Entidades JPA e enums
├── repository      # Interfaces Spring Data JPA
└── service         # Regras de negócio e cálculos
```

### Entidades e tabelas

| Entidade | Tabela | Principais campos |
| --- | --- | --- |
| `Usuario` | `usuarios` | `id`, `nomeCompleto`, `email`, `senha`, `criadoEm` |
| `Categoria` | `categorias` | `id`, `nome`, `tipo`, `cor`, `descricao`, `usuario` |
| `Transacao` | `transacoes` | `id`, `data`, `valor`, `tipo`, `categoria`, `formaPagamento`, `status`, `descricao`, `observacoes`, `usuario` |
| `Meta` | `metas` | `id`, `nome`, `valorAlvo`, `valorAtual`, `prazo`, `usuario` |

### Enums

- `TipoTransacao`: `RECEITA`, `DESPESA`
- `FormaPagamento`: `PIX`, `CARTAO`, `DINHEIRO`, `OUTRO`
- `StatusTransacao`: `PAGO`, `PENDENTE`

### Precisão financeira

Todos os valores monetários usam `BigDecimal` com:

```java
@Column(precision = 10, scale = 2)
```

Nenhum valor monetário utiliza `double` ou `float`.

---

## Como executar

### Pré-requisitos

- JDK 21 ou superior
- Internet no primeiro build (o Maven Wrapper baixa o Maven e as dependências)

### Windows

```powershell
git clone https://github.com/Vinicius-Sirino/granaplus.git
cd granaplus
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
git clone https://github.com/Vinicius-Sirino/granaplus.git
cd granaplus
./mvnw spring-boot:run
```

A API sobe em:

```text
http://localhost:8080
```

### H2 Console

```text
URL:      http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:granaplusdb
User:     sa
Password: (vazio)
```

> O banco é em memória. Ao reiniciar a aplicação, os dados são recriados pelo `DataSeeder`.

### Testes

```powershell
.\mvnw.cmd clean test
```

---

## Usuário de teste

Enquanto o JWT não é implementado, todos os endpoints utilizam o usuário criado automaticamente pelo seed:

```text
E-mail: teste@granaplus.com
Senha:  senha123
```

### Dados criados pelo seed

- 6 categorias: Alimentação, Moradia, Transporte, Lazer, Assinaturas e Salário
- 6 transações no mês atual (5 pagas e 1 pendente)
- 1 meta: Reserva de Emergência
  - Valor alvo: `R$ 10.000,00`
  - Valor atual: `R$ 3.500,00`

---

## Endpoints

### Categorias

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/categorias` | Lista as categorias do usuário |
| `POST` | `/api/categorias` | Cria uma categoria |

#### Criar categoria

```bash
curl -X POST http://localhost:8080/api/categorias \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Educação",
    "tipo": "DESPESA",
    "cor": "#6C5CE7",
    "descricao": "Cursos, livros e capacitações"
  }'
```

### Transações

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/transacoes` | Lista todas as transações do usuário |
| `GET` | `/api/transacoes?mes=12&ano=2026` | Lista transações do período |
| `POST` | `/api/transacoes` | Cria uma transação |
| `PUT` | `/api/transacoes/{id}` | Atualiza uma transação |
| `DELETE` | `/api/transacoes/{id}` | Exclui uma transação |

#### Criar transação

> Em um banco recém-criado, `categoriaId=5` corresponde a **Assinaturas**.

```bash
curl -X POST http://localhost:8080/api/transacoes \
  -H "Content-Type: application/json" \
  -d '{
    "data": "2026-12-18",
    "valor": 199.90,
    "tipo": "DESPESA",
    "categoriaId": 5,
    "formaPagamento": "PIX",
    "status": "PAGO",
    "descricao": "Curso de Java",
    "observacoes": "Teste via API"
  }'
```

#### Atualizar transação

```bash
curl -X PUT http://localhost:8080/api/transacoes/7 \
  -H "Content-Type: application/json" \
  -d '{
    "data": "2026-12-18",
    "valor": 149.90,
    "tipo": "DESPESA",
    "categoriaId": 5,
    "formaPagamento": "CARTAO",
    "status": "PAGO",
    "descricao": "Curso de Java (promoção)",
    "observacoes": null
  }'
```

#### Excluir transação

```bash
curl -X DELETE http://localhost:8080/api/transacoes/7
```

Resposta esperada: `204 No Content`.

### Dashboard

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/dashboard/resumo` | Retorna o resumo financeiro do mês atual |

```bash
curl http://localhost:8080/api/dashboard/resumo
```

#### Campos retornados

| Campo | Descrição |
| --- | --- |
| `saldoAtual` | Receitas pagas menos despesas pagas de todo o histórico |
| `entradasMes` | Receitas pagas no mês atual |
| `saidasMes` | Despesas pagas no mês atual |
| `saldoMes` | `entradasMes - saidasMes` |
| `percentualPoupado` | `saldoMes / entradasMes × 100` |
| `gastosPorCategoria` | Despesas pagas do mês agrupadas por categoria |
| `ultimasMovimentacoes` | Últimas 5 transações pagas |
| `metaReserva` | Progresso da meta de reserva |

#### Exemplo de resposta com os dados do seed

```json
{
  "mesReferencia": 12,
  "anoReferencia": 2026,
  "saldoAtual": 3379.55,
  "entradasMes": 5500.00,
  "saidasMes": 2120.45,
  "saldoMes": 3379.55,
  "percentualPoupado": 61.45,
  "gastosPorCategoria": [
    {
      "categoriaId": 2,
      "nome": "Moradia",
      "cor": "#4D96FF",
      "total": 1500.00,
      "percentual": 70.74
    }
  ],
  "ultimasMovimentacoes": [],
  "metaReserva": {
    "metaId": 1,
    "nome": "Reserva de Emergência",
    "valorAlvo": 10000.00,
    "valorAtual": 3500.00,
    "valorRestante": 6500.00,
    "percentual": 35.00,
    "prazo": "2027-06-08"
  }
}
```

---

## Regras de negócio

- Apenas transações com status `PAGO` entram nos cálculos do dashboard.
- `saldoAtual` considera todo o histórico de transações pagas.
- `entradasMes`, `saidasMes`, `saldoMes` e `gastosPorCategoria` consideram o mês atual.
- `percentualPoupado` retorna `0` quando não há entradas no mês.
- A categoria da transação precisa ser compatível com o tipo da transação:
  - Categoria `DESPESA` só aceita transação `DESPESA`
  - Categoria `RECEITA` só aceita transação `RECEITA`
- Ao criar uma transação sem `status`, o padrão é `PENDENTE`.
- A meta do dashboard prioriza uma meta cujo nome contenha "Reserva". Se não existir, usa a primeira meta do usuário.
- Valores monetários são normalizados para 2 casas decimais.

---

## Tratamento de erros

Erros são retornados em JSON padronizado:

```json
{
  "timestamp": "2026-12-08T12:14:09Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados da requisicao invalidos",
  "caminho": "/api/transacoes",
  "campos": [
    {
      "campo": "valor",
      "mensagem": "O valor deve ser maior que zero"
    }
  ]
}
```

| Status | Situação |
| --- | --- |
| `400` | Validação, regra de negócio ou corpo inválido |
| `404` | Recurso não encontrado para o usuário |
| `409` | Violação de integridade de dados |
| `500` | Erro interno inesperado |

---

## Segurança — Fase 1

Nesta fase, os endpoints estão liberados para desenvolvimento local:

- `BCryptPasswordEncoder` configurado como bean
- `/h2-console/**` liberado
- `/api/**` liberado
- `frameOptions` configurado como `sameOrigin` para o H2 Console
- CORS liberado para testes com frontend local

> A autenticação real com JWT está prevista para a Fase 2.

---

## Próximas fases

- [ ] Fase 2 — Cadastro/login de usuário e autenticação com JWT
- [ ] CRUD de metas
- [ ] Edição e exclusão de categorias
- [ ] Relatórios e filtros avançados
- [ ] Paginação nas listagens
- [ ] Migração para PostgreSQL
- [ ] Testes unitários e de integração dos endpoints
- [ ] Swagger/OpenAPI
- [ ] Frontend

---

## Licença

Projeto pessoal em desenvolvimento. Nenhuma licença definida até o momento.
