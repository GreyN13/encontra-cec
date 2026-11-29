# Encontra CEC — Sistema Escolar de Achados e Perdidos

Aplicação web desenvolvida para gerenciar os achados e perdidos do **Centro Educacional Cozzolino (CEC)**. O projeto reúne uma API REST em Java/Spring Boot e uma interface web em página única servida diretamente pelo próprio back-end na porta `8080`.

## O que o sistema faz

- **Catálogo e busca:** consulta paginada de objetos encontrados com filtros por status (`ENCONTRADO` / `DEVOLVIDO`), categoria, local e termo de busca.
- **Cadastro e edição:** registro de novos itens, categorias e locais/blocos escolares com validação dos dados.
- **Fluxo de devolução:** registro de entrega com nome do recebedor, turma/setor, data e observações, atualizando o status do item automaticamente no banco.
- **Resumo e relatórios:** painel inicial com indicadores de itens pendentes e devolvidos e histórico de devoluções.
- **Interface web integrada:** front-end responsivo em HTML, CSS e JavaScript puro, com tema claro/escuro, lista de itens salvos no navegador (`localStorage`) e monitoramento de conexão com a API.

## Tecnologias

- Java 21 · Spring Boot 3.5 (Web, Spring Data JPA, Bean Validation)
- MySQL · Flyway (migrations versionadas em `src/main/resources/db/migration`)
- OpenAPI 3 / Swagger UI · Lombok
- HTML5 · CSS3 · JavaScript (ES6+ / Fetch API)
- JUnit 5 · Mockito

## Como rodar

1. Garanta que o **MySQL** esteja rodando na porta `3306`. Por padrão, a aplicação usa o banco `encontracec` (`createDatabaseIfNotExist=true`) com usuário `root` e senha `root`. Se quiser mudar, defina as variáveis de ambiente:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/encontracec?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="sua_senha"
```

2. Suba a aplicação com o Maven Wrapper (não precisa ter o Maven instalado globalmente):

```powershell
.\mvnw.cmd spring-boot:run
```

3. Acesse no navegador:
   - Aplicação: `http://localhost:8080/`
   - Swagger UI: `http://localhost:8080/swagger-ui/index.html`

> Se quiser compartilhar localmente pela internet durante uma demonstração, basta subir o túnel com `cloudflared tunnel --url http://localhost:8080`: como o front-end e a API rodam na mesma origem, tudo funciona pelo mesmo link HTTPS.

## Principais rotas da API

- `GET /itens`, `GET /itens/{id}`, `GET /itens/resumo`, `POST /itens`, `PUT /itens/{id}`, `DELETE /itens/{id}`
- `GET /categorias`, `POST /categorias`, `PUT /categorias/{id}`, `DELETE /categorias/{id}`
- `GET /locais`, `POST /locais`, `PUT /locais/{id}`, `DELETE /locais/{id}`
- `POST /itens/{itemId}/devolucoes`, `GET /devolucoes`

## Testes

Os testes unitários das regras de negócio (`ItemServiceTest`, `CategoriaServiceTest`, `LocalServiceTest`, `DevolucaoServiceTest`) usam **JUnit 5** e **Mockito** e rodam sem precisar do MySQL ligado:

```powershell
.\mvnw.cmd test
```
