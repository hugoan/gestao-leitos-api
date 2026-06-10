# Gestão de Leitos API

API REST para gestão de leitos hospitalares.

---

## Tecnologias utilizadas

- Java 21
- Spring Boot 3
- Spring MVC
- Spring Data JPA
- Jakarta Validation
- Hibernate
- Flyway
- H2 Database
- Lombok
- Springdoc OpenAPI / Swagger
- Maven
- JUnit 5
- Mockito
- AssertJ

---

## Funcionalidades

- Listar leitos com seus respectivos status.
- Consultar status de um leito.
- Ocupar um leito disponível com um paciente.
- Desocupar um leito.
- Consultar o leito atual de um paciente.
- Transferir paciente para outro leito disponível.

---

## Pré-requisitos

Antes de executar o projeto, tenha instalado:

- Java 21
- Maven 3.9+
- Git

Verifique as versões:
```bash
java -version
```
```bash
mvn -version
```

---

## Como clonar o projeto
```bash
git clone git@github.com:hugoan/gestao-leitos-api.git
```

Acesse a pasta do projeto:
```bash
bash cd gestao-leitos-api
```

---

## Como executar o projeto
Para executar usando o perfil local:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```
A aplicação ficará disponível em: [http://localhost:8080](http://localhost:8080)

---

## Como executar os testes

Para executar os testes automatizados:
```bash
mvn test
```
Ou com limpeza do projeto antes da execução:
```bash
mvn clean test
```

---

## Como gerar o build

Para gerar o arquivo `.jar`:
```bash
mvn clean package
```
Depois, execute:
```bash
java -jar target/gestao-leitos-api-1.0.0.jar --spring.profiles.active=local
```

---

## Documentação da API

Com a aplicação em execução, acesse o Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
ou: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

---

## Banco de dados local

O projeto utiliza H2 Database no perfil local.
Console H2: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

As configurações locais do banco ficam no arquivo: src/main/resources/application-local.yml

---

## Migrations

O projeto utiliza Flyway para versionamento do banco de dados.

As migrations ficam em: src/main/resources/db/migration

Ao iniciar a aplicação, o Flyway executa automaticamente as migrations pendentes.

---

## Principais endpoints

### Leitos

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/leitos` | Lista todos os leitos |
| PUT | `/leitos/{codigoLeito}/paciente` | Ocupa um leito com um paciente |
| DELETE | `/leitos/{codigoLeito}/paciente` | Desocupa um leito |
| GET | `/leitos/{codigoLeito}/status` | Consulta o status de um leito |

### Pacientes

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/pacientes/{cpfPaciente}/leito` | Consulta o leito atual do paciente |
| PUT | `/pacientes/{cpfPaciente}/leito` | Transfere o paciente para outro leito |

