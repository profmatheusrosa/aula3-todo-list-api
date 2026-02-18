# 📋 Todo List API

API de gerenciamento de tarefas desenvolvida em **Spring Boot** para aprendizado de Java e desenvolvimento web.

## 📚 Documentação Completa

**👉 [Leia a documentação completa aqui](DOCUMENTACAO_COMPLETA.md)**

A documentação completa inclui:
- ✅ Explicação passo a passo de como o sistema funciona
- ✅ Sequência lógica de execução desde a inicialização
- ✅ Documentação detalhada de todas as classes
- ✅ Exemplos práticos de uso
- ✅ Conceitos importantes para iniciantes
- ✅ Fluxo de requisições HTTP detalhado

## 🚀 Início Rápido

### Pré-requisitos
- Java 21
- Maven 3.6+

### Como executar

```bash
# Compilar o projeto
mvn clean install

# Executar a aplicação
mvn spring-boot:run
```

A aplicação estará disponível em: `http://localhost:8080`

### Acessar o banco de dados H2
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:todo-db`
- Usuário: `sa`
- Senha: (deixe em branco)

## 🎯 Funcionalidades

- ✅ Criar, listar, atualizar e deletar tarefas
- ✅ Gerenciar usuários
- ✅ Criar ações (Actions) com fases (Phases)
- ✅ Compartilhar tarefas entre usuários
- ✅ Verificar conflitos de agenda
- ✅ Integração com API externa (DummyJSON)
- ✅ População automática de dados na inicialização

## Estrutura do Projeto

```
.
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── andrade/
│   │   │           └── todo_list_api/
│   │   │               ├── TodoListApiApplication.java
│   │   │               ├── config/
│   │   │               │   └── WebClientConfig.java
│   │   │               ├── controller/
│   │   │               │   ├── ActionController.java
│   │   │               │   ├── ExternalTodoController.java
│   │   │               │   ├── TaskController.java
│   │   │               │   └── UserController.java
│   │   │               ├── domain/
│   │   │               │   ├── Action.java
│   │   │               │   ├── Employee.java
│   │   │               │   ├── Phase.java
│   │   │               │   ├── Task.java
│   │   │               │   ├── User.java
│   │   │               │   └── dto/
│   │   │               │       ├── TaskDTO.java
│   │   │               │       └── TodoItemDTO.java
│   │   │               ├── enums/
│   │   │               │   └── Status.java
│   │   │               ├── exception/
│   │   │               │   └── GlobalExceptionHandler.java
│   │   │               ├── repository/
│   │   │               │   ├── ActionRepository.java
│   │   │               │   ├── EmployeeRepository.java
│   │   │               │   ├── PhaseRepository.java
│   │   │               │   ├── TaskRepository.java
│   │   │               │   └── UserRepository.java
│   │   │               └── service/
│   │   │                   ├── ActionAggregationService.java
│   │   │                   ├── ActionService.java
│   │   │                   ├── ExternalTodoService.java
│   │   │                   ├── SeedService.java
│   │   │                   └── TaskService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── com/
│               └── andrade/
│                   └── todo_list_api/
│                       └── TodoListApiApplicationTests.java
└── target/
    ├── classes/
    ├── generated-sources/
    └── test-classes/
```

## Lógica de Funcionamento

1. **Inicialização da Aplicação**: A classe `TodoListApiApplication.java` é o ponto de entrada da aplicação. Ela inicializa o contexto do Spring e configura os componentes necessários.

2. **Configuração de WebClient**: A classe `WebClientConfig.java` configura o cliente HTTP que será utilizado para fazer chamadas a APIs externas.

3. **Controladores**: Os controladores (`ActionController`, `ExternalTodoController`, `TaskController`, `UserController`) gerenciam as requisições HTTP e interagem com os serviços para processar as operações de CRUD (Criar, Ler, Atualizar, Excluir).

4. **Serviços**: As classes de serviço (`ActionService`, `TaskService`, etc.) contêm a lógica de negócios e interagem com os repositórios para acessar os dados.

5. **Repositórios**: As classes de repositório (`ActionRepository`, `TaskRepository`, etc.) são responsáveis pela comunicação com o banco de dados, utilizando Spring Data JPA.

6. **Modelos de Dados**: As classes de domínio (`Action`, `Task`, `User`, etc.) representam as entidades do sistema e são utilizadas para transferir dados entre as camadas da aplicação.

## Sequência de Chamadas

- Quando um usuário faz uma requisição para criar uma nova tarefa, a chamada passa pelo `TaskController`, que invoca o `TaskService`, que por sua vez utiliza o `TaskRepository` para persistir a nova tarefa no banco de dados.

- Para obter a lista de tarefas, a requisição é processada pelo `TaskController`, que chama o `TaskService` para buscar as tarefas no `TaskRepository` e retorna a lista ao usuário.

## 📖 Estrutura do Projeto

O projeto segue o padrão **MVC (Model-View-Controller)** adaptado para APIs REST:

```
Cliente HTTP → Controller → Service → Repository → Banco de Dados
```

### Camadas

- **Controller**: Recebe requisições HTTP e retorna respostas JSON
- **Service**: Contém a lógica de negócios (validações, regras)
- **Repository**: Faz operações no banco de dados (Spring Data JPA)
- **Domain/Entity**: Representa as tabelas do banco de dados

## 🔄 Fluxo de Execução

### Quando a aplicação inicia:
1. Java executa `main()` em `TodoListApiApplication`
2. Spring Boot inicializa e lê configurações
3. Spring cria instâncias de componentes (@Service, @Repository, @Controller)
4. Executa `SeedService` para popular banco com dados iniciais
5. Servidor web inicia na porta 8080

### Quando uma requisição HTTP chega:
1. Cliente envia requisição (ex: `POST /tasks`)
2. Spring roteia para o Controller apropriado
3. Controller valida dados e chama Service
4. Service executa lógica de negócio
5. Service chama Repository para acessar banco
6. Resposta volta: Repository → Service → Controller → Cliente

## 🛠️ Tecnologias Utilizadas

- **Java 21** - Linguagem de programação
- **Spring Boot 3.5.8** - Framework web
- **Spring Data JPA** - Acesso a banco de dados
- **H2 Database** - Banco de dados em memória
- **Lombok** - Reduz código boilerplate
- **WebFlux** - Chamadas HTTP reativas

## 📝 Endpoints Principais

### Tarefas
- `GET /tasks` - Lista todas as tarefas
- `POST /tasks` - Cria uma nova tarefa

### Usuários
- `GET /api/users` - Lista todos os usuários

### Ações
- `POST /actions/create` - Cria uma nova ação (com ou sem fases)

### Dados Externos
- `GET /api/external/todos` - Busca tarefas da API externa
- `GET /api/external/todos/{id}` - Busca tarefa específica

## 🎓 Para Iniciantes

Este projeto foi documentado especialmente para iniciantes em Java que dominam apenas Orientação a Objetos. 

**Recomendamos começar por:**
1. Ler a [Documentação Completa](DOCUMENTACAO_COMPLETA.md)
2. Entender como o sistema inicia (`TodoListApiApplication`)
3. Estudar uma requisição simples (ex: criar tarefa)
4. Explorar o código com os comentários explicativos

**Conceitos importantes abordados:**
- Injeção de Dependência
- Padrão Strategy
- Padrão Factory
- REST APIs
- JPA/Hibernate
- Spring Boot Annotations

## 📄 Licença

Este é um projeto educacional para aprendizado.
