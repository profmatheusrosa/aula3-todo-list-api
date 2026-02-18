# todo-list-api

Este projeto é uma API de gerenciamento de tarefas, onde os usuários podem criar, ler, atualizar e excluir tarefas. Abaixo está uma visão geral da organização do projeto e da lógica de funcionamento.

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

## Documentação do Código

Cada classe e método do projeto será documentado detalhadamente para explicar sua funcionalidade e como ele se encaixa na lógica geral da aplicação. Isso incluirá:
- Descrições de classes e métodos.
- Exemplos de uso.
- Explicações sobre a lógica de negócios implementada.

Essa documentação será útil para estudantes que estão aprendendo Java Orientado a Objetos e desejam entender como construir uma aplicação web utilizando Spring Framework.
