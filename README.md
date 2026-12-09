# Sistema de Biblioteca (Console)

Sistema de gerenciamento de biblioteca em Java puro, executado no terminal. Permite cadastrar usuários e livros, realizar empréstimos, registrar devoluções com cálculo de multa por atraso e gerar relatórios analíticos.

Projeto de estudo: versão atualizada até o **Capítulo 2 (Java Moderno: Streams, Optional, Records e Text Blocks)** da apostila de Back-end Java Júnior. Nas próximas etapas evolui para Maven, API REST com Spring Boot e PostgreSQL.

## Tecnologias

- Java 17 ou superior (desenvolvido no JDK 21 / 24)
- **Java Moderno:** Stream API (`filter`, `map`, `groupingBy`, ordenação), `Optional`, `record` com construtor compacto e *text blocks*
- `java.time` (`LocalDate`, `ChronoUnit`, `DateTimeFormatter`) para datas e prazos
- Collections (`LinkedHashMap` para usuários e livros, `ArrayList` para empréstimos)
- Git e GitHub

## Funcionalidades

- **Usuários:** cadastrar, listar, buscar por nome, atualizar (nome e e-mail) e excluir.
- **Livros:** cadastrar, listar, buscar por título, atualizar (título, autor e ano) e excluir.
- **Empréstimos:** realizar empréstimo, listar todos, listar por usuário e devolver livro.
- **Relatórios (Stream API & DTOs):**
  - Livros disponíveis para empréstimo
  - Livros agrupados por autor
  - Usuários com empréstimos ativos
  - Top 3 livros mais emprestados
  - Resumo de empréstimos abertos e encerrados formatados via `ResumoEmprestimoDTO`
- Dados de demonstração carregados na inicialização (4 usuários, 8 livros e 4 empréstimos).

## Regras de negócio

| Regra | Detalhe |
|---|---|
| IDs | Gerados automaticamente e nunca alterados depois de criados |
| Nome, título e autor | Mínimo de 3 caracteres (espaços nas pontas são ignorados) |
| E-mail | Precisa conter `@` |
| Disponibilidade | Livro emprestado fica indisponível; ao devolver, volta a ficar disponível |
| Limite de empréstimos | No máximo **3 empréstimos ativos** por usuário |
| Prazo | Informado em dias no momento do empréstimo (data prevista = hoje + dias) |
| Multa | **R$ 1,50 por dia de atraso**, calculada na devolução |
| Histórico | Devolver não apaga o empréstimo: ele passa para o status `DEVOLVIDO` |
| Exclusão | Não é possível excluir usuário ou livro com empréstimo **ativo** |
| Devolução repetida | Devolver um empréstimo já devolvido é recusado |

## Como executar

Pré-requisito: JDK 17 ou superior instalado (`java -version`).

Na pasta `src`, que contém os pacotes `model`, `dto`, `exception`, `service` e `UI`:

```bash
# compilar
javac -encoding UTF-8 -d ../bin model/*.java dto/*.java exception/*.java service/*.java UI/*.java

# executar
java -Dfile.encoding=UTF-8 -cp ../bin UI.Main
