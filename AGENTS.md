# AGENTS.md — Contexto do projeto Grana+

Este arquivo orienta agentes de código (OpenCode, Copilot, Cursor etc.) que forem trabalhar neste repositório.

## Visão geral

O **Grana+** é um sistema web de gestão financeira pessoal com lançamento manual de transações. Não há integração bancária, open finance ou processamento de pagamentos.

O repositório contém, por enquanto, apenas o **backend (API REST)**. O frontend ainda não foi implementado.

## Estado atual

- **Fase 1 concluída:** API funcional com H2 em memória, seed de dados, CRUD de transações, criação/listagem de categorias e dashboard.
- **Autenticação real ainda não existe:** os endpoints usam o usuário de teste criado pelo `DataSeeder`.
- **Banco:** H2 em memória (`jdbc:h2:mem:granaplusdb`); PostgreSQL está previsto para uma fase futura.
- **Frontend:** previsto em HTML5, CSS3 e JavaScript puro, ainda não iniciado.

## Stack e ferramentas

| Item | Definição |
| --- | --- |
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Segurança | Spring Security 7.2 + BCrypt |
| Persistência | Spring Data JPA / Hibernate 7.4 |
| Banco atual | H2 2.5 em memória |
| Banco futuro | PostgreSQL |
| Build | Maven Wrapper 3.10.2 |
| Frontend futuro | HTML5, CSS3 e JavaScript puro, responsivo e acessível (WCAG 2.1 AA) |
| Segurança futura | HTTPS em produção + hashing de credenciais |
| Versionamento | Git e GitHub |

## Como executar

```powershell
# Windows
.\mvnw.cmd spring-boot:run
```

```bash
# Linux/macOS
./mvnw spring-boot:run
```

Testes:

```powershell
.\mvnw.cmd clean test
```

API: `http://localhost:8080`  
H2 Console: `http://localhost:8080/h2-console`

```text
JDBC URL: jdbc:h2:mem:granaplusdb
User:     sa
Password: (vazio)
```

## Usuário de teste

```text
E-mail: teste@granaplus.com
Senha:  senha123
```

O seed é idempotente: se o usuário já existir, o `DataSeeder` não recria os dados. Como o H2 é em memória, tudo é recriado a cada restart.

## Arquitetura obrigatória

Pacote raiz: `com.granaplus.api`

```text
config       # Segurança, CORS e DataSeeder
controller   # Endpoints REST
dto          # Requests/Responses (records); nunca expor entidades
exception    # Exceções e @RestControllerAdvice
model        # Entidades JPA e enums
repository   # Spring Data JPA
service      # Regras de negócio e cálculos
```

### Convenções do projeto

- Controllers **não** devem retornar entidades JPA; sempre usar DTOs.
- Valores monetários **sempre** em `BigDecimal` com `@Column(precision = 10, scale = 2)`. Nunca usar `double` ou `float`.
- Nomear tabelas explicitamente em português e no plural: `usuarios`, `categorias`, `transacoes`, `metas`.
- Evitar SQL nativo específico de H2. Preferir derived queries do Spring Data ou JPQL.
- Enums são persistidos como `VARCHAR` com `@Enumerated(EnumType.STRING)` e `@JdbcTypeCode(SqlTypes.VARCHAR)` para portabilidade.
- Usar `BigDecimal` com escala 2 nas respostas monetárias.
- Usar validação Jakarta (`@NotNull`, `@NotBlank`, `@DecimalMin`, `@Digits`, `@Pattern`, `@Size`).
- Erros devem ser tratados no `GlobalExceptionHandler`, retornando o formato `ErroResponse`.
- Manter a separação em camadas e a injeção de dependência via construtor (Lombok `@RequiredArgsConstructor`).

## Regras de negócio já implementadas

- Apenas transações `PAGO` entram no dashboard.
- `saldoAtual` = receitas pagas de todo o histórico − despesas pagas de todo o histórico.
- `entradasMes` e `saidasMes` consideram o mês atual.
- `saldoMes` = `entradasMes - saidasMes`.
- `percentualPoupado` = `saldoMes / entradasMes × 100`; retorna `0` se não houver entradas.
- `gastosPorCategoria` agrupa as despesas pagas do mês atual.
- `ultimasMovimentacoes` retorna as 5 últimas transações pagas.
- A categoria precisa ser do mesmo tipo da transação (`RECEITA`/`DESPESA`).
- Transação criada sem `status` assume `PENDENTE`.
- A meta do dashboard prioriza uma meta com "Reserva" no nome; senão usa a primeira meta do usuário.

## Endpoints existentes

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/api/categorias` | Lista categorias do usuário de teste |
| `POST` | `/api/categorias` | Cria categoria |
| `GET` | `/api/transacoes` | Lista transações |
| `GET` | `/api/transacoes?mes=12&ano=2026` | Filtra por período |
| `POST` | `/api/transacoes` | Cria transação |
| `PUT` | `/api/transacoes/{id}` | Atualiza transação |
| `DELETE` | `/api/transacoes/{id}` | Exclui transação |
| `GET` | `/api/dashboard/resumo` | Resumo financeiro do mês |

## Segurança na Fase 1

Configuração temporária para desenvolvimento local:

- `/api/**` liberado
- `/h2-console/**` liberado
- `frameOptions` em `sameOrigin`
- CORS liberado
- `BCryptPasswordEncoder` configurado

Não considerar essa configuração pronta para produção. A Fase 2 deve introduzir cadastro/login e JWT.

## Roadmap

1. Fase 2: cadastro/login e JWT
2. CRUD de metas
3. Edição/exclusão de categorias
4. Relatórios e filtros avançados
5. Paginação
6. Migração para PostgreSQL
7. Testes unitários e de integração
8. Swagger/OpenAPI
9. Frontend HTML/CSS/JS com WCAG 2.1 AA

## Documentação

- `README.md`: visão geral, execução, endpoints, exemplos `curl`, regras e roadmap.
- `AGENTS.md`: contexto e convenções para agentes de código.

## Cuidados

- Não commitar credenciais, tokens, arquivos `.env` ou o diretório `.m2`.
- `target/`, `.idea/` e arquivos locais já estão no `.gitignore`.
- O H2 é em memória; não usar como banco persistente.
- Antes de concluir alterações, rodar `.\mvnw.cmd clean test`.
