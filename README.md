## 🚀 API em produção

**Deploy:** https://desenvolvimento-apis-backend-production.up.railway.app

**Swagger UI:** https://desenvolvimento-apis-backend-production.up.railway.app/swagger-ui/index.html

**Especificação OpenAPI:** https://desenvolvimento-apis-backend-production.up.railway.app/v3/api-docs

**Hospedagem:** Railway  
**Banco de dados:** PostgreSQL hospedado no Railway

# API de Gerenciamento de Alunos — Semanas 05, 06 e 07

Projeto acadêmico desenvolvido em Java com Spring Boot para gerenciamento de alunos, evoluindo com recursos de validação, tratamento de exceções, paginação, autenticação JWT e controle de acesso por perfil.

## Tecnologias utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- PostgreSQL
- Maven
- Jakarta Bean Validation
- Lombok
- JWT (JSON Web Token)
- JJWT
- BCrypt
- Springdoc OpenAPI / Swagger

## Funcionalidades

- Cadastro, consulta, atualização e exclusão de alunos.
- Validação dos dados recebidos pela API.
- Tratamento global de exceções.
- Padronização das respostas de erro em JSON.
- Exceções personalizadas para regras de negócio.
- Paginação, filtros e ordenação de resultados.
- Metadados e links de navegação (HATEOAS).
- Cadastro e autenticação de usuários.
- Geração e validação de tokens JWT.
- Criptografia de senhas com BCrypt.
- Controle de acesso baseado em perfis: COMUM e ADMIN.
- Documentação da API com Swagger.

---

# Semana 05 — Validação e Tratamento de Erros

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
| 401 | Falha de autenticação |
| 403 | Acesso negado por falta de permissão |
| 404 | Recurso ou rota não encontrada |
| 409 | Conflito por RA duplicado |
| 500 | Erro interno do servidor |

## Exceções personalizadas

A aplicação possui exceções específicas para tratar regras de negócio, permitindo identificar situações como tentativas de cadastro de alunos com RA já existente.

Essas exceções são capturadas pelo tratamento global e retornam o código HTTP correspondente.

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

# Semana 06 — Paginação, Filtros e Ordenação

## Funcionalidades implementadas

A API de alunos foi atualizada para oferecer recursos de paginação, ordenação e filtragem de dados.

- **Paginação:** utilização dos parâmetros `page` e `limit` para controlar a quantidade de registros retornados.
- **Limite de registros:** o parâmetro `limit` possui valor máximo de 100 registros.
- **Ordenação:** permite ordenar os resultados por `id`, `nome`, `idade` ou `ra`, utilizando `sort` e `order`.
- **Filtro por nome:** permite localizar alunos pelo nome.
- **Filtros por idade:** permite definir idade mínima (`minAge`) e máxima (`maxAge`).
- **Metadados:** a resposta apresenta total de registros, quantidade por página, página atual e total de páginas.
- **HATEOAS:** disponibiliza links para primeira, última, próxima e página anterior.

## Exemplos de requisições

```http
GET /alunos?page=0&limit=10
GET /alunos?sort=nome&order=desc
GET /alunos?nome=João
GET /alunos?minAge=20&maxAge=22
GET /alunos?page=0&limit=2&sort=nome&order=asc
```

## Estrutura da resposta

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

## Reflexão

Retornar todos os registros do banco de dados de uma só vez pode consumir muita memória, sobrecarregar o servidor e aumentar o tráfego de rede, podendo causar lentidão ou até indisponibilidade da aplicação.

A paginação permite retornar apenas uma parte dos dados por requisição, melhorando o desempenho e a escalabilidade.

Os metadados padronizados facilitam o trabalho do desenvolvedor frontend, pois permitem construir componentes de paginação genéricos, identificar a página atual e navegar entre os resultados sem precisar calcular manualmente todas as informações.

---

# Semana 07 — Autenticação JWT e Controle de Acesso

## Funcionalidades implementadas

A API recebeu uma camada de segurança utilizando Spring Security e JSON Web Token (JWT).

As funcionalidades implementadas incluem:

- Cadastro de usuários por meio do endpoint `/register`.
- Validação de credenciais por meio do endpoint `/login`.
- Criptografia das senhas com BCrypt antes de armazená-las no banco de dados.
- Geração de tokens JWT após autenticação bem-sucedida.
- Validação dos tokens nas requisições protegidas.
- Identificação do usuário e de seu perfil por meio das informações do JWT.
- Controle de acesso baseado em dois perfis: `COMUM` e `ADMIN`.
- Proteção contra operações não autorizadas.
- Documentação dos endpoints com Swagger e suporte à autenticação Bearer.

## Cadastro e autenticação

O cadastro de novos usuários é realizado pelo endpoint `POST /register`.

Os usuários cadastrados recebem inicialmente o perfil `COMUM`. A senha é processada utilizando BCrypt, e somente o hash é armazenado no banco de dados.

O login é realizado pelo endpoint `POST /login`. Após verificar o e-mail e a senha informados, a aplicação gera um token JWT contendo o identificador do usuário e seu perfil.

O token possui validade de 24 horas e deve ser enviado no cabeçalho `Authorization` das requisições protegidas, utilizando o formato:

```http
Authorization: Bearer <token>
```

## Controle de acesso por perfil

A aplicação utiliza dois níveis de permissão:

| Perfil | Permissões |
|---|---|
| COMUM | Pode acessar os recursos que exigem autenticação, respeitando as restrições de autorização. |
| ADMIN | Possui permissão administrativa para excluir usuários. |

O Spring Security utiliza o perfil presente no token JWT para verificar se o usuário pode executar determinada operação.

O endpoint `DELETE /usuarios/{id}` é restrito ao perfil `ADMIN`. Caso um usuário autenticado com perfil `COMUM` tente executar essa operação, a API retorna `403 Forbidden`.

## Endpoints de autenticação e usuários

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| POST | `/register` | Público | Cadastra um novo usuário |
| POST | `/login` | Público | Autentica o usuário e gera um JWT |
| GET | `/perfil` | Autenticado | Retorna o identificador e o perfil do usuário autenticado |
| DELETE | `/usuarios/{id}` | ADMIN | Exclui um usuário pelo identificador |

As demais rotas não liberadas explicitamente na configuração de segurança exigem autenticação por JWT.

## Segurança das senhas

As senhas não são armazenadas em texto puro. A aplicação utiliza BCrypt para gerar hashes antes da persistência.

O BCrypt é um algoritmo de hash de senhas que utiliza salt e um custo computacional configurável, dificultando ataques de tentativa e erro.

A autenticação compara a senha informada com o hash armazenado, sem precisar recuperar a senha original.

## Documentação com Swagger

Foi utilizada a biblioteca Springdoc OpenAPI para disponibilizar a documentação interativa dos endpoints.

A documentação permite visualizar as rotas, métodos HTTP, parâmetros e operações disponíveis, além de executar requisições diretamente pela interface.

O esquema de segurança Bearer JWT foi configurado para permitir a utilização de tokens nos testes dos endpoints protegidos.

**Acesso à documentação:**

`http://localhost:8080/swagger-ui/index.html`

**Especificação OpenAPI:**

`http://localhost:8080/v3/api-docs`

## Reflexão

### 1. Por que armazenar senhas em texto puro ou utilizando criptografia reversível é uma prática insegura?

Armazenar senhas em texto puro permite que qualquer pessoa que consiga acessar indevidamente o banco de dados visualize diretamente as credenciais dos usuários.

A utilização de criptografia reversível também apresenta riscos, pois, caso a chave utilizada seja comprometida, as senhas originais poderão ser recuperadas.

Por isso, a aplicação utiliza BCrypt, que realiza o hash das senhas. Esse processo não foi projetado para ser revertido: durante o login, a senha informada é comparada com o hash armazenado.

Dessa maneira, mesmo que o banco de dados seja comprometido, as senhas não estarão disponíveis diretamente para quem obteve acesso aos registros.

### 2. Como a documentação com Swagger melhora a segurança e a agilidade da equipe?

O Swagger facilita a comunicação entre os desenvolvedores, apresentando de forma organizada os endpoints, os parâmetros necessários, os modelos de dados e as respostas da API.

A documentação interativa também permite testar as operações diretamente, reduzindo o tempo gasto com configurações manuais e facilitando a identificação de problemas durante a integração.

Em relação à segurança, o Swagger permite documentar os requisitos de autenticação, como o uso de Bearer JWT, deixando claro quais operações precisam de credenciais.

Entretanto, a documentação não substitui os mecanismos de segurança do backend. A autenticação e a autorização continuam sendo aplicadas pelo Spring Security.

---

# Diagramas

## 1. Diagrama de casos de uso

O diagrama apresenta as principais interações dos usuários com a API e diferencia as permissões dos perfis COMUM e ADMIN.

```mermaid
flowchart TD
    COMUM([Usuário COMUM])
    ADMIN([Usuário ADMIN])

    CAD[Realizar cadastro]
    LOGIN[Realizar login]
    PERFIL[Consultar perfil]
    ALUNOS[Consultar e gerenciar alunos]
    EXCLUIR[Excluir usuários]

    COMUM --> CAD
    COMUM --> LOGIN
    COMUM --> PERFIL
    COMUM --> ALUNOS

    ADMIN --> LOGIN
    ADMIN --> PERFIL
    ADMIN --> ALUNOS
    ADMIN --> EXCLUIR
```

## 2. Diagrama de classes

Representação simplificada das principais classes envolvidas no processo de autenticação e autorização.

```mermaid
classDiagram
    class Usuario {
        Long id
        String nome
        String email
        String senha
        String perfil
    }

    class UsuarioRepository {
        findByEmail()
        existsByEmail()
    }

    class UsuarioService {
        registrar()
        login()
        excluir()
    }

    class JwtService {
        gerarToken()
        validarToken()
    }

    class JwtAuthenticationFilter {
        doFilterInternal()
    }

    class UsuarioController {
        registrar()
        login()
        perfil()
        excluir()
    }

    UsuarioController --> UsuarioService
    UsuarioService --> UsuarioRepository
    UsuarioService --> JwtService
    JwtAuthenticationFilter --> JwtService
    UsuarioRepository --> Usuario
```

## 3. Diagrama de atividade — autenticação

O fluxo apresenta as etapas realizadas durante o login, desde o recebimento das credenciais até a emissão do token JWT.

```mermaid
flowchart TD
    A([Início]) --> B[Receber e-mail e senha]
    B --> C[Localizar usuário pelo e-mail]
    C --> D{Usuário encontrado?}

    D -- Não --> E[Retornar erro 401]
    D -- Sim --> F[Comparar senha com hash BCrypt]

    F --> G{Senha válida?}
    G -- Não --> E
    G -- Sim --> H[Gerar token JWT]

    H --> I[Incluir ID e perfil no token]
    I --> J[Retornar token Bearer]
    J --> K([Fim])

    E --> K
```

## 4. Diagrama do banco de dados

Representação lógica das duas entidades principais utilizadas pela aplicação.

```mermaid
erDiagram
    ALUNOS {
        BIGINT id PK
        STRING nome
        INTEGER idade
        STRING ra UK
    }

    USUARIOS {
        BIGINT id PK
        STRING nome
        STRING email UK
        STRING senha
        STRING perfil
    }
```

---

# Configuração e execução

## Pré-requisitos

- Java 21 ou superior.
- PostgreSQL instalado.
- Maven (ou utilização do Maven Wrapper incluído no projeto).

## Banco de dados

Crie um banco de dados chamado `aula-sb` no PostgreSQL.

Configure as credenciais por meio de variáveis de ambiente.

No arquivo `application.properties`, a conexão utiliza as variáveis:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/aula-sb
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

jwt.secret=${JWT_SECRET}
```

Configure as seguintes variáveis de ambiente:

- `DB_PASSWORD`: senha de acesso ao PostgreSQL.
- `JWT_SECRET`: chave secreta utilizada para assinar os tokens JWT. Deve ser uma chave Base64 com pelo menos 256 bits.

**Importante:** não compartilhe senhas, tokens ou chaves secretas no repositório. As credenciais devem permanecer nas variáveis de ambiente ou na configuração local de execução da IDE.

## Executar a aplicação

No Windows, utilize o terminal na pasta do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

A API ficará disponível em:

`http://localhost:8080`

## Testes da API

Os testes foram realizados utilizando Postman e Swagger, verificando cenários de sucesso e falha.

Entre os cenários testados estão:

- Cadastro de aluno com dados válidos.
- Envio de campos inválidos.
- Tentativa de cadastro com RA duplicado.
- Envio de JSON malformado.
- Consulta de recursos inexistentes.
- Paginação e ordenação de alunos.
- Aplicação dos filtros por nome e idade.
- Cadastro de usuário.
- Login com geração de token JWT.
- Verificação do hash BCrypt armazenado no banco de dados.
- Acesso ao endpoint `/perfil` com token válido.
- Tentativa de exclusão de usuário com perfil COMUM, retornando `403 Forbidden`.
- Exclusão de usuário com perfil ADMIN, retornando `204 No Content`.
- Autenticação Bearer JWT diretamente pelo Swagger.

---

**Atividade:** Desenvolvimento de APIs e Backend — Semanas 05, 06 e 07  
**Temas:** Validação e tratamento de erros; paginação, filtros e ordenação; autenticação JWT, autorização por perfil e documentação de APIs.

---

# Semana 08 — Conclusão, Testes e Deploy

## Revisão final do projeto

Foram integradas as funcionalidades desenvolvidas ao longo do semestre:

- CRUD de alunos.
- Validação de dados e tratamento global de exceções.
- Paginação, filtros, ordenação e metadados.
- Autenticação e autorização utilizando JWT.
- Criptografia de senhas com BCrypt.
- Controle de acesso por perfil COMUM e ADMIN.
- Documentação interativa com Swagger.
- Configuração de variáveis de ambiente para proteger credenciais.

## Testes automatizados

Foi criada uma coleção de testes no Postman, exportada em formato JSON e disponibilizada na pasta `docs`.

A coleção contém verificações automáticas dos principais fluxos da API, com **9 testes aprovados e nenhuma falha** na execução completa.

| Cenário | Resultado esperado |
|---|---:|
| Cadastro de usuário | 201 |
| Login e geração de JWT | 200 |
| Acesso ao perfil autenticado | 200 |
| Acesso sem token | 401 |
| Exclusão com perfil COMUM | 403 |
| Cadastro com dados inválidos | 400 |
| Consulta de aluno inexistente | 404 |

## Evidências

As capturas de tela e a coleção de testes estão disponíveis em:

- `docs/` — coleção exportada do Postman.
- `docs/evidencias/execucao-completa-postman.png` — execução completa com 9 testes aprovados.
- `docs/evidencias/404-producao.png` — demonstração do erro 404 em produção.

## Deploy em nuvem

A aplicação foi publicada utilizando Railway, com um serviço Spring Boot e um banco de dados PostgreSQL hospedado na própria plataforma.

A aplicação utiliza variáveis de ambiente para configuração das credenciais do banco de dados e da chave secreta JWT.

O Swagger também está disponível publicamente, permitindo consultar e testar os endpoints da API em produção.

**URL da API:**

https://desenvolvimento-apis-backend-production.up.railway.app

**Documentação Swagger:**

https://desenvolvimento-apis-backend-production.up.railway.app/swagger-ui/index.html

## Testes realizados em produção

Foram realizados testes diretamente na API hospedada na nuvem, confirmando o funcionamento dos seguintes cenários:

- Cadastro de usuário no PostgreSQL hospedado.
- Autenticação e geração de JWT.
- Acesso à rota protegida `/perfil`.
- Bloqueio de acesso sem autenticação.
- Restrição de operações administrativas para usuários COMUM.
- Validação de dados inválidos.
- Tratamento de consulta a aluno inexistente.

Todos os sete cenários apresentaram os códigos HTTP esperados.

## Reflexão final

### Qual a diferença entre "funciona na minha máquina" e "está pronto para produção"? Por que a tríade Documentação (Swagger), Testes (Coleções/QA) e Deploy (Nuvem) é o que separa um projeto de estudante de um projeto profissional?

Uma aplicação funcionar na máquina do desenvolvedor não significa que esteja preparada para produção. No ambiente local, normalmente existe um cenário controlado, com configurações conhecidas e acesso direto aos recursos necessários. Em produção, existem variáveis de rede, configurações de infraestrutura, segurança, concorrência e disponibilidade que precisam ser consideradas.

A documentação com Swagger facilita a comunicação e permite que outros desenvolvedores conheçam e utilizem os recursos da API. Os testes demonstram, por meio de resultados reproduzíveis, que os principais fluxos funcionam e que situações de erro são tratadas corretamente. Já o deploy em nuvem comprova que a aplicação consegue executar fora do ambiente de desenvolvimento e disponibilizar seus serviços para acesso externo.

Esses três elementos se complementam: a documentação explica como utilizar o sistema, os testes verificam sua confiabilidade e o deploy demonstra seu funcionamento em um ambiente real. Assim, o desenvolvimento deixa de ser apenas a implementação de funcionalidades e passa a contemplar também qualidade, segurança, disponibilidade e manutenção do software.

---

**Atividade:** Desenvolvimento de APIs e Backend — Semana 08  
**Tema:** Conclusão, testes, documentação e deploy de uma API REST.
