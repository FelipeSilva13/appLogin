# App Login

Aplicação de autenticação com cadastro de usuários, login por formulário web e API REST. O projeto foi construído com Spring Boot e serve como uma base didática para fluxos de autenticação com senha criptografada e JWT.

## O que a aplicação faz

- Cria usuários com e-mail único e senha de, no mínimo, 8 caracteres.
- Normaliza o e-mail (remove espaços e converte para minúsculas) antes de gravar ou autenticar.
- Armazena senhas usando BCrypt; a senha em texto puro não é persistida nem retornada pela API.
- Autentica pela interface web e grava o JWT em um cookie `HttpOnly` com `SameSite=Lax`.
- Protege a rota `/home`, que só é exibida com um token JWT válido.
- Disponibiliza endpoints REST para cadastro e login.

## Tecnologias

| Área | Tecnologia |
| --- | --- |
| Linguagem | Java 21 |
| Framework | Spring Boot 3.5.8 |
| Interface web | Spring MVC + Thymeleaf |
| Persistência | Spring Data JPA + H2 |
| Senhas | BCrypt (`spring-security-crypto`) |
| Tokens | JJWT 0.12.6 |
| Testes | JUnit 5 + MockMvc |

## Como executar

Pré-requisito: Java 21 instalado.

```powershell
.\mvnw.cmd spring-boot:run
```

Após a inicialização, abra:

- `http://localhost:8080/register` para criar uma conta;
- `http://localhost:8080/login` para entrar;
- `http://localhost:8080/home` para a página autenticada.

O banco H2 é em memória; seus dados são removidos quando a aplicação é encerrada. O console H2 está disponível em `http://localhost:8080/h2-console`, com a URL JDBC configurada em `application.properties`.

## Rotas

| Método | Rota | Descrição |
| --- | --- | --- |
| `GET` | `/` | Redireciona para o login |
| `GET` | `/register` | Exibe o formulário de cadastro |
| `POST` | `/register` | Cria um usuário pela interface web |
| `GET` / `POST` | `/login` | Exibe e processa o login web |
| `GET` | `/home` | Página protegida por cookie JWT |
| `GET` | `/logout` | Remove o cookie de autenticação |
| `POST` | `/api/auth/register` | Cria usuário pela API |
| `POST` | `/api/auth/login` | Retorna JWT e e-mail pela API |

Exemplo de cadastro pela API:

```json
POST /api/auth/register
{
  "email": "pessoa@exemplo.com",
  "password": "senha-segura"
}
```

## Testes

Execute a suíte completa com:

```powershell
.\mvnw.cmd test
```

Os testes verificam a inicialização do contexto, criação e validação de JWT (inclusive expiração), cadastro, login, acesso bloqueado sem autenticação, acesso à página protegida, logout e os fluxos de sucesso e erro da API.

## Análise e pontos para produção

A aplicação está funcional para o escopo atual e tem boa separação entre controllers, serviço de usuários, serviço JWT e repositório. Para um ambiente de produção, ainda são recomendados estes ajustes:

- Definir `APP_JWT_SECRET` com um segredo aleatório forte; o valor padrão é exclusivo para desenvolvimento.
- Trocar o H2 por um banco persistente, como PostgreSQL ou MySQL, e usar migrações de schema (Flyway ou Liquibase).
- Habilitar o atributo `Secure` no cookie quando a aplicação estiver sob HTTPS.
- Substituir o logout via `GET` por `POST` e adotar proteção CSRF se a autenticação continuar baseada em cookies.
- Implementar autenticação para endpoints REST protegidos, incluindo validação do token `Bearer`.
- Adicionar recuperação de senha, confirmação de e-mail, limitação de tentativas de login e auditoria.
- Criar perfis separados de configuração para desenvolvimento, teste e produção.
