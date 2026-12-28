# Sistema de Biblioteca (Console)

Sistema de gerenciamento de biblioteca em Java executado no terminal. Permite cadastrar usuários e livros, realizar empréstimos, registrar devoluções com cálculo de multa por atraso, consultar histórico e gerar relatórios.

Projeto de estudo da apostila de **Back-end Java Júnior**: já conta com **Streams, `Optional` e `record`** (Cap. 2), estrutura **Maven**, **Java 21** e **testes automatizados com JUnit 5**. Nas próximas etapas evolui para API REST com Spring Boot e PostgreSQL.

## Tecnologias

- **Java 21 LTS**
- **Apache Maven** com **Maven Wrapper** (dependências, build e empacotamento)
- **JUnit 5** (`junit-jupiter` 5.11.4) + `maven-surefire-plugin`
- `java.time` (`LocalDate`, `ChronoUnit`, `DateTimeFormatter`) para datas e prazos
- Collections (`LinkedHashMap` para usuários e livros, `ArrayList` para empréstimos)
- Streams API, `Optional` e Java `record` (`ResumoEmprestimoDTO`)
- Git e GitHub

## Funcionalidades

- **Usuários:** cadastrar, listar, buscar por nome, atualizar (nome e e-mail) e excluir.
- **Livros:** cadastrar, listar, buscar por título, atualizar (título, autor e ano) e excluir.
- **Empréstimos:** realizar empréstimo, listar todos, listar por usuário e devolver livro.
- **Relatórios:** livros disponíveis, livros por autor, usuários com empréstimos ativos, top 3 livros mais emprestados, empréstimos em aberto e empréstimos encerrados.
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

Pré-requisito: **JDK 21** instalado (`java -version`).

Não é necessário instalar o Maven: o projeto inclui o **Maven Wrapper**, que baixa a versão configurada na primeira execução (requer internet).

### 1. Clonar o repositório

```bash
git clone https://github.com/JoaoVitorAlvesiva/Sistema-biblioteca.git
cd Sistema-biblioteca
```

### 2. Testar e empacotar

Windows (PowerShell):

```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

Linux ou macOS:

```bash
./mvnw clean test
./mvnw clean package
```

- `clean test`: compila o projeto e executa os testes.
- `clean package`: faz o mesmo e gera o `.jar` em `target/`.

Com o Maven instalado, também é possível usar `mvn clean test` e `mvn clean package`.

### 3. Executar a aplicação

Depois do `clean package`:

```bash
java -jar target/sistema-biblioteca-1.0-SNAPSHOT.jar
```

## Testes

| Classe | O que verifica |
|---|---|
| `LivroTest` | Emprestar torna o livro indisponível; emprestar um livro indisponível lança exceção |
| `SistemaBibliotecaTest` | Buscar um livro inexistente lança exceção; título com menos de 3 caracteres é recusado |

## Estrutura do projeto

```
.mvn/             -> configuração do Maven Wrapper
src/
  main/java/io/github/joaovitoralvesiva/
    dto/          -> ResumoEmprestimoDTO
    exception/    -> ValidacaoException, BuscaException, LimiteEmprestimosException
    model/        -> Usuario, Livro, Emprestimo, StatusEmprestimo
    service/      -> SistemaBiblioteca (regras de negócio, Singleton)
    ui/           -> Main (menus e entrada de dados)
  test/java/io/github/joaovitoralvesiva/
    model/        -> LivroTest
    service/      -> SistemaBibliotecaTest
mvnw, mvnw.cmd    -> scripts do Maven Wrapper
pom.xml
```

## Decisões técnicas

- **Encapsulamento:** atributos privados e métodos que expressam intenção, como `emprestar()` e `devolver()`.
- **Singleton** em `SistemaBiblioteca`, que concentra as regras; o `Main` cuida apenas de menu e entrada.
- **Exceções próprias** para validação, busca e limite de empréstimos.
- **Histórico preservado:** a devolução altera o status do empréstimo, sem apagá-lo.
- **`Map` para usuários e livros:** busca direta por ID; o `LinkedHashMap` mantém a ordem de cadastro.
- **DTO com `record`:** os relatórios de empréstimos retornam apenas os dados necessários.

## Próximos passos

- Trocar `double` por `BigDecimal` no cálculo da multa.
- Atualizar o status para `ATRASADO` automaticamente.
- Validar duplicidade de nome, e-mail e título também no cadastro.
- Mover a validação para dentro das entidades.
- Ampliar os testes (limite de empréstimos, multa e exclusão).
- Criar a API REST com Spring Boot e PostgreSQL.

## Autor

João Vitor Alves Silva — [LinkedIn](https://www.linkedin.com/in/joao-vitor-alves-silva-aaa8bb2aa) · [GitHub](https://github.com/JoaoVitorAlvesiva)