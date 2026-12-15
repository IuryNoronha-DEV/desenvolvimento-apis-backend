# API de Gerenciamento de Alunos — Semana 05

Projeto acadêmico desenvolvido em Java com Spring Boot para gerenciamento de alunos, dando continuidade às atividades de Desenvolvimento de APIs.

## Tecnologias utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- Jakarta Bean Validation
- Lombok

## Funcionalidades

- Cadastro de alunos.
- Consulta de alunos.
- Atualização e exclusão de alunos.
- Validação dos dados recebidos pela API.
- Tratamento global de exceções.
- Padronização das respostas de erro em JSON.
- Exceções personalizadas para regras de negócio.

## Validação de dados

A API utiliza validações para impedir o cadastro de informações inválidas.

As principais regras implementadas são:

- O nome do aluno não pode ser vazio.
- A idade deve ser maior que zero.
- O RA deve ser obrigatório e positivo.
- Não é permitido cadastrar alunos com o mesmo RA.

As validações são executadas antes da persistência dos dados no banco de dados.

## Tratamento global de exceções

Foi implementado um tratamento global de exceções utilizando `@RestControllerAdvice`, centralizando o tratamento de erros da aplicação.

As respostas de erro seguem um padrão JSON contendo:

- `status`: código HTTP.
- `error`: identificação do erro.
- `message`: descrição do problema.
- `details`: detalhes adicionais da ocorrência.
- `timestamp`: data e horário do erro.

### Códigos HTTP utilizados

| Código | Descrição |
|---|---|
| 201 | Cadastro realizado com sucesso |
| 400 | Dados inválidos ou JSON malformado |
| 404 | Recurso ou rota não encontrada |
| 409 | Conflito por RA duplicado |
| 500 | Erro interno do servidor |

## Exceções personalizadas

A aplicação possui exceções específicas para tratar regras de negócio, permitindo identificar situações como tentativas de cadastro de alunos com RA já existente.

Essas exceções são capturadas pelo tratamento global e retornam o código HTTP correspondente.

## Configuração e execução

### Pré-requisitos

- Java 21 ou superior.
- PostgreSQL instalado.
- Maven.

### Banco de dados

Crie um banco de dados chamado `aula-sb` no PostgreSQL.

Configure as credenciais por meio de variáveis de ambiente.

No arquivo `application.properties`, a senha é definida por:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/aula-sb
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
```

Configure a variável de ambiente `DB_PASSWORD` com a senha do seu PostgreSQL.

**Importante:** não compartilhe senhas ou credenciais de acesso no repositório.

### Executar a aplicação

No Windows, utilize o terminal na pasta do projeto:

```bash
mvnw.cmd spring-boot:run
```

A API ficará disponível em:

`http://localhost:8080`

## Testes da API

Os testes foram realizados utilizando o Postman, verificando cenários de sucesso e falha, incluindo:

- Cadastro de aluno com dados válidos.
- Envio de campos inválidos.
- Tentativa de cadastro com RA duplicado.
- Envio de JSON malformado.
- Consulta de recursos inexistentes.
- Tratamento de erros da aplicação.

## Reflexão

### 1. Por que expor o stack trace diretamente para o usuário final é uma falha de segurança gravíssima?

O stack trace apresenta informações internas sobre a execução da aplicação, como estrutura de pastas, nomes de classes, bibliotecas utilizadas e detalhes da implementação.

Expor essas informações pode facilitar o trabalho de pessoas mal-intencionadas, permitindo identificar possíveis vulnerabilidades e planejar ataques contra o servidor.

Por isso, os detalhes técnicos devem permanecer nos registros internos da aplicação, enquanto o usuário recebe uma mensagem de erro genérica e segura.

### 2. Como um padrão consistente de mensagens de erro ajuda os desenvolvedores frontend?

Um padrão consistente facilita a comunicação entre o backend e o frontend, pois estabelece uma estrutura previsível para as respostas da API.

Dessa forma, o frontend consegue identificar automaticamente o tipo de erro, interpretar o código HTTP, apresentar mensagens adequadas ao usuário e indicar quais campos precisam ser corrigidos.

Isso evita tratamentos improvisados para cada situação e torna a integração entre as aplicações mais simples e organizada.

---

**Atividade:** Desenvolvimento de APIs — Semana 05  
**Tema:** Validação de dados, tratamento global de exceções e padronização de mensagens de erro.

## Semana 06 – Paginação, Filtros e Ordenação

### Funcionalidades implementadas

A API de alunos foi atualizada para oferecer recursos de paginação, ordenação e filtragem de dados.

- **Paginação:** utilização dos parâmetros `page` e `limit` para controlar a quantidade de registros retornados.
- **Limite de registros:** o parâmetro `limit` possui valor máximo de 100 registros.
- **Ordenação:** permite ordenar os resultados por `id`, `nome`, `idade` ou `ra`, utilizando `sort` e `order`.
- **Filtro por nome:** permite localizar alunos pelo nome.
- **Filtros por idade:** permite definir idade mínima (`minAge`) e máxima (`maxAge`).
- **Metadados:** a resposta apresenta total de registros, quantidade por página, página atual e total de páginas.
- **HATEOAS:** disponibiliza links para primeira, última, próxima e página anterior.

### Exemplos de requisições

```http
GET /alunos?page=0&limit=10
GET /alunos?sort=nome&order=desc
GET /alunos?nome=João
GET /alunos?minAge=20&maxAge=22
GET /alunos?page=0&limit=2&sort=nome&order=asc
```

### Estrutura da resposta

A API retorna os registros dentro de `data` e as informações de navegação dentro de `meta`.

```json
{
  "data": [],
  "meta": {
    "totalItems": 3,
    "itemsPerPage": 2,
    "currentPage": 0,
    "totalPages": 2,
    "first": "/alunos?page=0&limit=2",
    "prev": null,
    "next": "/alunos?page=1&limit=2",
    "last": "/alunos?page=1&limit=2"
  }
}
```

### Reflexão

Retornar todos os registros do banco de dados de uma só vez pode consumir muita memória, sobrecarregar o servidor e aumentar o tráfego de rede, podendo causar lentidão ou até indisponibilidade da aplicação.

A paginação permite retornar apenas uma parte dos dados por requisição, melhorando o desempenho e a escalabilidade.

Os metadados padronizados facilitam o trabalho do desenvolvedor frontend, pois permitem construir componentes de paginação genéricos, identificar a página atual e navegar entre os resultados sem precisar calcular manualmente todas as informações.

