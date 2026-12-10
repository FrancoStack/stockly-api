# Stockly API

API REST para cadastro de produtos e controle de estoque. O projeto permite consultar, cadastrar, atualizar e excluir produtos, além de registrar entradas e saídas de estoque.

## Tecnologias

- Java 21
- Spring Boot 3.5
- Spring Web e Spring Data JPA
- H2 Database (padrão) e PostgreSQL (opcional)
- Bean Validation
- Maven e JUnit

## Como executar

É necessário ter o JDK 21 e o Maven 3.6.3 ou superior instalados. Abra o terminal na pasta que contém o `pom.xml`:

```bash
mvn spring-boot:run
```

A API fica disponível em `http://localhost:8080/api/products`. O banco H2 é criado automaticamente na pasta `data/` e mantém os produtos entre execuções. Não é necessário instalar um servidor de banco de dados.

## Endpoints

| Método | Rota | Descrição | Sucesso |
| --- | --- | --- | --- |
| POST | `/api/products` | Cadastrar produto | 201 |
| GET | `/api/products` | Listar produtos | 200 |
| GET | `/api/products?name=mouse` | Buscar por nome | 200 |
| GET | `/api/products/{id}` | Consultar por ID | 200 |
| PUT | `/api/products/{id}` | Atualizar nome e preço | 200 |
| PATCH | `/api/products/{id}/stock` | Alterar estoque | 200 |
| DELETE | `/api/products/{id}` | Excluir produto | 204 |

## Exemplos de requisição

### Cadastrar um produto

`POST /api/products`

```json
{
  "name": "Mouse sem fio",
  "price": 89.90,
  "quantity": 20
}
```

Resposta (201 Created, com o ID gerado pelo banco):

```json
{
  "id": 1,
  "name": "Mouse sem fio",
  "price": 89.90,
  "quantity": 20
}
```

### Atualizar produto

`PUT /api/products/1`

```json
{"name": "Mouse sem fio USB", "price": 99.90}
```

### Registrar entrada ou saída

`PATCH /api/products/1/stock`

```json
{"change": -5}
```

Um valor positivo representa entrada e um valor negativo representa saída. Se o estoque era 20, passa a ser 15. Uma saída maior que o estoque disponível retorna HTTP 400. A quantidade inicial deve ser zero ou positiva, o preço deve ser positivo e o nome não pode estar vazio. Um ID inexistente retorna HTTP 404.

O arquivo `requests.http` contém exemplos de todos os endpoints. Pode ser usado com o HTTP Client do IntelliJ IDEA ou com a extensão REST Client do VS Code. Também é possível copiar as requisições para o Postman. Ajuste `productId` para o ID devolvido no cadastro.

## Estrutura

```text
src/main/java/com/stockly/api/
├── controller/     # endpoints HTTP
├── dto/            # dados de entrada e validação
├── model/          # entidade Product
├── repository/     # acesso ao banco
├── service/        # regras de negócio
└── StocklyApplication.java
```

Os DTOs são classes Java tradicionais com getters, setters e anotações de validação. A injeção de dependências é feita por construtor. O repositório usa os métodos CRUD do Spring Data JPA e uma consulta por nome. A listagem não define uma ordem específica.

O controller recebe a requisição, o service valida a operação e o repository acessa o banco de dados. A tabela `products` tem quatro colunas: `id`, `name`, `price` e `quantity`. O preço usa `BigDecimal` para evitar problemas de precisão com valores monetários.

## PostgreSQL (opcional)

Crie um banco chamado `stockly` em uma instalação local de PostgreSQL (`CREATE DATABASE stockly;`). Em seguida, defina `DB_URL`, `DB_USER` e `DB_PASSWORD` de acordo com sua instalação. Não salve a senha no repositório.

Exemplo no PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/stockly"
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "SUA_SENHA_LOCAL"
mvn spring-boot:run '-Dspring-boot.run.profiles=postgres'
```

No Bash:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/stockly
export DB_USER=postgres
export DB_PASSWORD='SUA_SENHA_LOCAL'
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Testes

```bash
mvn test
```

Há sete testes de integração para criação, busca, edição, movimentação, estoque insuficiente, validação e exclusão. Os testes usam um banco H2 separado em memória. O workflow de CI executa o comando acima a cada push e pull request.

## Escopo

Projeto de estudo, para execução local. Não inclui autenticação, histórico de movimentações, paginação nem controle de concorrência para múltiplas operações simultâneas. O Hibernate cria/atualiza a tabela automaticamente em desenvolvimento. Essas decisões mantêm o projeto pequeno; para produção, seriam necessários controle de acesso, migrações e consistência concorrente do estoque.

## Referências

- [Spring: Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
- [Spring: Accessing Data with JPA](https://spring.io/guides/gs/accessing-data-jpa/)
- [Spring Boot: System Requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html)
- [Spring Boot: Dependency Injection](https://docs.spring.io/spring-boot/reference/using/spring-beans-and-dependency-injection.html)
- [Spring Data JPA: Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)
- [Spring MVC: RequestBody and validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/requestbody.html)
