# 📚 Documentação Completa - Todo List API

## 🎯 Introdução

Esta documentação foi criada para iniciantes em Java que dominam apenas Orientação a Objetos e desejam entender como funciona uma aplicação Spring Boot completa. Vamos explicar **passo a passo** como o sistema funciona, desde a inicialização até as chamadas de API.

---

## 📋 Índice

1. [Visão Geral do Projeto](#visão-geral-do-projeto)
2. [Arquitetura do Sistema](#arquitetura-do-sistema)
3. [Como o Sistema Inicia](#como-o-sistema-inicia)
4. [Estrutura de Pastas e Responsabilidades](#estrutura-de-pastas-e-responsabilidades)
5. [Fluxo de Execução Detalhado](#fluxo-de-execução-detalhado)
6. [Documentação das Classes](#documentação-das-classes)
7. [Exemplos Práticos de Uso](#exemplos-práticos-de-uso)

---

## 🏗️ Visão Geral do Projeto

Este é um sistema de gerenciamento de tarefas (Todo List) que permite:
- Criar, listar, atualizar e excluir tarefas
- Gerenciar usuários
- Criar ações (Actions) com fases (Phases)
- Integrar com APIs externas para buscar dados
- Compartilhar tarefas entre usuários

**Tecnologias utilizadas:**
- **Java 21** - Linguagem de programação
- **Spring Boot 3.5.8** - Framework para criar aplicações web
- **Spring Data JPA** - Para acesso a banco de dados
- **H2 Database** - Banco de dados em memória
- **Lombok** - Para reduzir código boilerplate
- **WebFlux** - Para chamadas HTTP reativas

---

## 🏛️ Arquitetura do Sistema

O projeto segue o padrão **MVC (Model-View-Controller)** adaptado para APIs REST:

```
┌─────────────────┐
│   Cliente HTTP  │ (Postman, navegador, etc.)
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Controller    │ ← Recebe requisições HTTP
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│    Service      │ ← Lógica de negócios
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Repository    │ ← Acesso ao banco de dados
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Banco de Dados │ (H2 em memória)
└─────────────────┘
```

**Camadas explicadas:**
1. **Controller**: Recebe requisições HTTP e retorna respostas
2. **Service**: Contém a lógica de negócios (validações, regras)
3. **Repository**: Faz operações no banco de dados (salvar, buscar, deletar)
4. **Domain/Entity**: Representa as tabelas do banco de dados

---

## 🚀 Como o Sistema Inicia

### Passo 1: O Ponto de Entrada

Quando você executa a aplicação, o Java procura pelo método `main`:

```1:11:src/main/java/com/andrade/todo_list_api/TodoListApiApplication.java
package com.andrade.todo_list_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TodoListApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(TodoListApiApplication.class, args);
	}
```

**O que acontece aqui?**

1. A anotação `@SpringBootApplication` diz ao Spring: "Esta é a classe principal, configure tudo automaticamente"
2. O método `main` é o primeiro código executado quando você roda a aplicação
3. `SpringApplication.run()` inicia o servidor web embutido (geralmente na porta 8080)

**Analogia:** É como ligar um carro - você gira a chave (main) e o motor (Spring) inicia todos os sistemas.

### Passo 2: Configuração Automática

O Spring Boot lê o arquivo `application.properties`:

```1:15:src/main/resources/application.properties
spring.application.name=todo-list-api

spring.datasource.url=jdbc:h2:mem:todo-db
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect

spring.web.resources.add-mappings=true
```

**O que cada linha faz?**

- `spring.datasource.url`: Define onde está o banco de dados (H2 em memória)
- `spring.h2.console.enabled=true`: Permite acessar o banco via navegador em `/h2-console`
- `spring.jpa.hibernate.ddl-auto=update`: Cria/atualiza tabelas automaticamente

### Passo 3: Inicialização dos Componentes

O Spring procura por classes anotadas e as instancia:

- `@Service` → Classes de serviço
- `@Repository` → Classes de repositório
- `@Controller` / `@RestController` → Classes que recebem requisições HTTP
- `@Configuration` → Classes de configuração

**Exemplo:** Quando o Spring encontra `@Service` em `TaskService`, ele cria uma instância e a guarda para usar depois (isso se chama **Injeção de Dependência**).

### Passo 4: Seed de Dados (População Inicial)

Após tudo estar pronto, o Spring executa métodos marcados com `@PostConstruct`:

```31:76:src/main/java/com/andrade/todo_list_api/service/SeedService.java
    @PostConstruct
    public void seed() {
        try {
            // fetch users
            UserListResponse users = webClient.get()
                    .uri("/users")
                    .retrieve()
                    .bodyToMono(UserListResponse.class)
                    .block();

            if (users != null && users.getUsers() != null) {
                List<User> list = users.getUsers().stream().map(u -> {
                    User user = new User();
                    user.setId(u.getId());
                    user.setFirstName(u.getFirstName());
                    user.setLastName(u.getLastName());
                    user.setEmail(u.getEmail());
                    return user;
                }).collect(Collectors.toList());
                userRepository.saveAll(list);
            }

            // fetch todos and convert to tasks (basic mapping)
            TodoListResponse todos = webClient.get()
                    .uri("/todos")
                    .retrieve()
                    .bodyToMono(TodoListResponse.class)
                    .block();

            if (todos != null && todos.getTodos() != null) {
                List<Task> tasks = todos.getTodos().stream().map(t -> {
                    Task task = new Task();
                    task.setTitle(t.getTodo());
                    task.setDescription(null);
                    task.setStatus(t.isCompleted() ? Status.DONE : Status.TODO);
                    task.setPublic(false);
                    // try to set owner if user exists
                    userRepository.findById(t.getUserId()).ifPresent(task::setOwner);
                    return task;
                }).collect(Collectors.toList());
                taskRepository.saveAll(tasks);
            }
        } catch (Exception ex) {
            System.out.println("Seed error: " + ex.getMessage());
        }
    }
```

**O que acontece?**

1. A aplicação faz uma chamada HTTP para `https://dummyjson.com/users` (API externa)
2. Converte os dados recebidos em objetos `User` e salva no banco
3. Faz outra chamada para buscar tarefas e converte em `Task`
4. Agora o banco já tem dados para testar!

**Sequência visual:**
```
Início → Spring Boot inicia → Lê configurações → Cria componentes → Executa @PostConstruct → Servidor pronto na porta 8080
```

---

## 📁 Estrutura de Pastas e Responsabilidades

```
src/main/java/com/andrade/todo_list_api/
│
├── 📄 TodoListApiApplication.java    → Ponto de entrada (main)
│
├── 📂 config/                        → Configurações do sistema
│   └── WebClientConfig.java          → Configura o cliente HTTP
│
├── 📂 controller/                    → Recebe requisições HTTP
│   ├── TaskController.java           → Endpoints de tarefas
│   ├── UserController.java           → Endpoints de usuários
│   ├── ActionController.java         → Endpoints de ações
│   └── ExternalTodoController.java   → Endpoints de dados externos
│
├── 📂 service/                       → Lógica de negócios
│   ├── TaskService.java              → Regras de negócio de tarefas
│   ├── ActionService.java            → Regras de negócio de ações
│   ├── ExternalTodoService.java      → Busca dados de API externa
│   ├── SeedService.java              → Popula banco na inicialização
│   ├── ActionAggregationService.java → Calcula totais de ações
│   └── 📂 creation/                  → Estratégias de criação
│       ├── ActionCreationFactory.java
│       ├── ActionCreationStrategy.java
│       ├── SimpleActionCreationStrategy.java
│       └── PhaseBasedActionCreationStrategy.java
│
├── 📂 repository/                    → Acesso ao banco de dados
│   ├── TaskRepository.java
│   ├── UserRepository.java
│   ├── ActionRepository.java
│   └── EmployeeRepository.java
│
├── 📂 domain/                        → Entidades (tabelas do banco)
│   ├── Task.java
│   ├── User.java
│   ├── Action.java
│   ├── Phase.java
│   ├── Employee.java
│   └── 📂 dto/                       → Objetos de transferência de dados
│       ├── TaskDTO.java
│       ├── request/
│       └── response/
│
├── 📂 enums/                         → Enumerações
│   └── Status.java                   → TODO, DOING, DONE
│
└── 📂 exception/                     → Tratamento de erros
    └── GlobalExceptionHandler.java
```

---

## 🔄 Fluxo de Execução Detalhado

Vamos ver **exatamente** o que acontece quando você faz uma requisição HTTP.

### Exemplo 1: Criar uma Tarefa

**Requisição HTTP:**
```
POST http://localhost:8080/tasks
Content-Type: application/json

{
  "title": "Estudar Java",
  "description": "Ler documentação do Spring",
  "status": "TODO",
  "ownerId": 1,
  "isPublic": false
}
```

**Passo a passo:**

1. **Cliente envia requisição** → Chega no servidor na porta 8080

2. **Spring roteia para o Controller correto:**
   ```15:24:src/main/java/com/andrade/todo_list_api/controller/TaskController.java
   @RestController
   @RequestMapping("/tasks")
   public class TaskController {
   
       private final TaskService taskService;
   
       @Autowired
       public TaskController(TaskService taskService) {
           this.taskService = taskService;
       }
   ```
   - `@RequestMapping("/tasks")` diz: "Este controller atende requisições em `/tasks`"
   - O Spring **injeta** automaticamente o `TaskService` no construtor

3. **Controller recebe a requisição:**
   ```35:40:src/main/java/com/andrade/todo_list_api/controller/TaskController.java
       @PostMapping
       public ResponseEntity<Task> createTask(@RequestBody Task task) {
           // Call the service to save the new task
           Task createdTask = taskService.createTask(task);
           return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
       }
   ```
   - `@PostMapping` = aceita requisições POST
   - `@RequestBody` = converte o JSON recebido em objeto `Task`
   - Chama `taskService.createTask(task)`

4. **Service executa a lógica de negócio:**
   ```200:202:src/main/java/com/andrade/todo_list_api/service/TaskService.java
       public Task createTask(Task task) {
           return taskRepository.save(task);
       }
   ```
   - Validações poderiam ser feitas aqui
   - Chama `taskRepository.save(task)`

5. **Repository salva no banco:**
   - O Spring Data JPA automaticamente converte o objeto `Task` em SQL:
   ```sql
   INSERT INTO task (title, description, status, owner_id) 
   VALUES ('Estudar Java', 'Ler documentação do Spring', 'TODO', 1);
   ```

6. **Resposta volta:**
   ```
   HTTP 201 Created
   {
     "id": 1,
     "title": "Estudar Java",
     "description": "Ler documentação do Spring",
     "status": "TODO"
   }
   ```

**Fluxo visual:**
```
Cliente → TaskController → TaskService → TaskRepository → Banco de Dados
                                                              ↓
Cliente ← TaskController ← TaskService ← TaskRepository ← (dados salvos)
```

### Exemplo 2: Listar Tarefas Visíveis para um Usuário

**Requisição:**
```
GET http://localhost:8080/tasks?userId=1
```

**Fluxo:**

1. **Controller recebe:**
   ```27:32:src/main/java/com/andrade/todo_list_api/controller/TaskController.java
       @GetMapping
       public ResponseEntity<List<Task>> getAllTasks() {
           // Call the service to get all tasks
           List<Task> tasks = taskService.getAllTasks();
           return ResponseEntity.ok(tasks);
       }
   ```

2. **Service busca e filtra:**
   ```52:61:src/main/java/com/andrade/todo_list_api/service/TaskService.java
       public List<TaskResponse> listVisible(Long userId) {
           List<Task> all = taskRepository.findAll();
           return all.stream().filter(t -> {
               if (t.isPublic())
                   return true;
               if (t.getOwner() != null && t.getOwner().getId().equals(userId))
                   return true;
               return t.getParticipants().stream().anyMatch(u -> u.getId().equals(userId));
           }).map(this::toResponse).collect(Collectors.toList());
       }
   ```
   - Busca todas as tarefas
   - Filtra: mostra se for pública, se o usuário é dono, ou se é participante
   - Converte para `TaskResponse` (DTO)

3. **Repository executa SQL:**
   ```sql
   SELECT * FROM task;
   ```

4. **Retorna lista filtrada**

---

## 📖 Documentação das Classes

### 🎯 Classes de Domínio (Entidades)

#### User.java
Representa um usuário do sistema.

```11:19:src/main/java/com/andrade/todo_list_api/domain/User.java
    @Id
    private Long id;
    /// / mantemos o id do DummyJSON para facilitar o seed
    private String firstName;
    private String lastName;
    private String email;
```

**Anotações importantes:**
- `@Entity`: Diz ao JPA que esta classe é uma tabela no banco
- `@Table(name = "users")`: Nome da tabela no banco
- `@Id`: Campo que é a chave primária
- `@Data` (Lombok): Gera automaticamente getters, setters, toString, equals, hashCode

**Relacionamentos:**
- Um `User` pode ser dono de várias `Task` (relacionamento `@ManyToOne` em Task)

#### Task.java
Representa uma tarefa.

```13:35:src/main/java/com/andrade/todo_list_api/domain/Task.java
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 2000)
    private String description;
    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    private Status status;
    private boolean isPublic;

    @ManyToOne
    private User owner;

    @ManyToMany
    @JoinTable(name = "task_participants",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private List<User> participants = new ArrayList<>();
```

**Explicação dos relacionamentos:**
- `@ManyToOne private User owner`: Muitas tarefas para um usuário (dono)
- `@ManyToMany private List<User> participants`: Muitas tarefas para muitos usuários (participantes)
- `@JoinTable`: Cria tabela intermediária `task_participants` para relacionamento muitos-para-muitos

**Status:**
- `@Enumerated(EnumType.STRING)`: Salva o enum como string no banco ("TODO", "DOING", "DONE")

#### Action.java
Representa uma ação (projeto maior que pode ter fases).

```20:42:src/main/java/com/andrade/todo_list_api/domain/Action.java
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @ManyToOne
    @JoinColumn(name = "responsible_id")
    private Employee responsible;

    private LocalDate startDate;
    private LocalDate plannedEndDate;
    private LocalDate effectiveEndDate;
    private BigDecimal totalCost = BigDecimal.ZERO;

    @ManyToMany
    private Set<Employee> participants = new HashSet<>();

    @OneToMany(mappedBy = "action", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Phase> phases = new ArrayList<>();
```

**Relacionamentos:**
- `@OneToMany private List<Phase> phases`: Uma ação tem muitas fases
- `cascade = CascadeType.ALL`: Quando salvar uma Action, salva as Phases também
- `orphanRemoval = true`: Se remover uma Action, remove as Phases órfãs

#### Phase.java
Representa uma fase dentro de uma ação.

```18:47:src/main/java/com/andrade/todo_list_api/domain/Phase.java
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String phaseName;
    @ManyToOne
    @JoinColumn(name = "responsible_id")
    private Employee responsible;

    private LocalDate startDate;
    private LocalDate plannedEndDate;
    private LocalDate effectiveEndDate;

    private BigDecimal cost = BigDecimal.ZERO;

    @ManyToMany
    @JoinTable(
            name = "phase_participants",
            joinColumns = @JoinColumn(name = "phase_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id")
    )
    private Set<Employee> participants = new HashSet<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "action_id")
    @JsonBackReference
    private Action action;
```

**Relacionamento com Action:**
- `@ManyToOne private Action action`: Muitas fases para uma ação
- `@JsonBackReference`: Evita loop infinito ao serializar JSON (Action → Phase → Action → ...)

#### Status.java (Enum)
Define os possíveis status de uma tarefa.

```3:5:src/main/java/com/andrade/todo_list_api/enums/Status.java
public enum Status {
    TODO, DOING, DONE
}
```

**Uso:** `task.setStatus(Status.TODO);`

---

### 🎮 Controllers (Recebem Requisições HTTP)

#### TaskController.java
Gerencia requisições relacionadas a tarefas.

```15:44:src/main/java/com/andrade/todo_list_api/controller/TaskController.java
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // This method retrieves all tasks from the database.
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        // Call the service to get all tasks
        List<Task> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }

    // This method creates a new task in the database.
    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        // Call the service to save the new task
        Task createdTask = taskService.createTask(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    // Additional methods for updating and deleting tasks can be added here.
    // ...existing code...
}
```

**Anotações:**
- `@RestController`: Combina `@Controller` + `@ResponseBody` (retorna JSON automaticamente)
- `@RequestMapping("/tasks")`: Todas as rotas começam com `/tasks`
- `@GetMapping`: Aceita requisições GET
- `@PostMapping`: Aceita requisições POST
- `@RequestBody`: Converte JSON do corpo da requisição em objeto Java
- `ResponseEntity`: Permite controlar status HTTP e corpo da resposta

**Endpoints disponíveis:**
- `GET /tasks` → Lista todas as tarefas
- `POST /tasks` → Cria uma nova tarefa

#### ActionController.java
Gerencia requisições relacionadas a ações.

```9:23:src/main/java/com/andrade/todo_list_api/controller/ActionController.java
@RestController
@RequestMapping("/actions")
public class ActionController {

    private final ActionService service;

    public ActionController(ActionService service) {
        this.service = service;
    }

    @PostMapping("/create")
    public Action create(@RequestBody ActionCreateRequest request) {
        return service.create(request);
    }
}
```

**Fluxo:**
1. Recebe `ActionCreateRequest` (DTO)
2. Chama `ActionService.create()`
3. Retorna `Action` criada

#### UserController.java
Lista usuários.

```12:23:src/main/java/com/andrade/todo_list_api/controller/UserController.java
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping
    public List<User> all(){
        return userRepository.findAll();
    }
}
```

**Observação:** Este controller acessa diretamente o repository (não usa service). Em projetos maiores, é melhor sempre usar service.

#### ExternalTodoController.java
Busca dados de API externa.

```12:29:src/main/java/com/andrade/todo_list_api/controller/ExternalTodoController.java
@RestController
@RequestMapping("/api/external/todos")
@RequiredArgsConstructor
public class ExternalTodoController {

    private final ExternalTodoService externalTodoService;


    @GetMapping
    public TodoListResponseDTO all() {
        return externalTodoService.getAllTodos();
    }

    @GetMapping("/{id}")
    public TodoItemDTO getById(@PathVariable Long id) {
        return externalTodoService.getTodoById(id);
    }
}
```

**Anotações:**
- `@PathVariable Long id`: Pega o valor da URL (ex: `/api/external/todos/5` → id = 5)

---

### ⚙️ Services (Lógica de Negócios)

#### TaskService.java
Contém toda a lógica de negócio relacionada a tarefas.

**Métodos principais:**

1. **`create(TaskDTO dto)`** - Cria uma tarefa com validações:
   ```63:105:src/main/java/com/andrade/todo_list_api/service/TaskService.java
       public TaskResponse create(TaskDTO dto) {
           // validate owner exists
           User owner = userRepository.findById(dto.getOwnerId())
                   .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "owner not found"));

           Task t = new Task();
           t.setTitle(dto.getTitle());
           t.setDescription(dto.getDescription());
           t.setDueDate(parseDueDate(dto.getDueDate()));
           t.setStatus(Status.valueOf(dto.getStatus()));
           t.setPublic(dto.isPublic());
           t.setOwner(owner);

           // add participants if provided
           if (dto.getParticipantIds() != null) {
               for (Long pid : dto.getParticipantIds()) {
                   userRepository.findById(pid).ifPresent(t.getParticipants()::add);
               }
           }

           // check conflicts
           if (t.getDueDate() != null) {
               for (Long pid : t.getParticipants().stream().map(User::getId).toList()) {
                   List<Task> userTasks = taskRepository.findByOwnerIdOrParticipantsId(pid, pid);
                   for (Task existing : userTasks) {
                       if (existing.getDueDate() != null && existing.getDueDate().equals(t.getDueDate())) {
                           throw new ResponseStatusException(HttpStatus.CONFLICT,
                                   "Conflito de agenda para usuário " + pid);
                       }
                   }
               }
               // also check owner
               List<Task> ownerTasks = taskRepository.findByOwnerIdOrParticipantsId(owner.getId(), owner.getId());
               for (Task existing : ownerTasks) {
                   if (existing.getDueDate() != null && existing.getDueDate().equals(t.getDueDate())) {
                       throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflito de agenda para owner");
                   }
               }
           }

           Task saved = taskRepository.save(t);
           return toResponse(saved);
       }
   ```

   **O que faz:**
   - Valida se o dono existe
   - Cria a tarefa
   - Adiciona participantes
   - **Verifica conflitos de agenda** (não permite duas tarefas no mesmo horário para o mesmo usuário)
   - Salva e retorna

2. **`listVisible(Long userId)`** - Lista tarefas visíveis:
   ```52:61:src/main/java/com/andrade/todo_list_api/service/TaskService.java
       public List<TaskResponse> listVisible(Long userId) {
           List<Task> all = taskRepository.findAll();
           return all.stream().filter(t -> {
               if (t.isPublic())
                   return true;
               if (t.getOwner() != null && t.getOwner().getId().equals(userId))
                   return true;
               return t.getParticipants().stream().anyMatch(u -> u.getId().equals(userId));
           }).map(this::toResponse).collect(Collectors.toList());
       }
   ```

   **Regras de visibilidade:**
   - Tarefa pública → sempre visível
   - Usuário é dono → visível
   - Usuário é participante → visível
   - Caso contrário → não visível

3. **`update(Long id, Long requesterId, TaskDTO dto)`** - Atualiza tarefa:
   - Só o dono pode atualizar
   - Valida conflitos de agenda
   - Atualiza campos

4. **`delete(Long id, Long requesterId)`** - Deleta tarefa:
   - Só o dono pode deletar

5. **`share(Long id, Long requesterId, List<Long> participantIds)`** - Compartilha tarefa:
   - Adiciona participantes à tarefa
   - Só o dono pode compartilhar

#### ActionService.java
Gerencia criação de ações usando o padrão **Strategy**.

```10:24:src/main/java/com/andrade/todo_list_api/service/ActionService.java
@Service
@AllArgsConstructor
public class ActionService {

    private final ActionRepository actionRepository;
    private final ActionCreationFactory actionCreationFactory;

    public Action create(ActionCreateRequest request) {
        Action action = actionCreationFactory.create(request);
        return actionRepository.save(action);

    }
```

**Padrão Strategy:**
- Dependendo se a requisição tem fases ou não, usa estratégia diferente:
  - `SimpleActionCreationStrategy` → se não tem fases
  - `PhaseBasedActionCreationStrategy` → se tem fases

#### ActionCreationFactory.java
Escolhe a estratégia correta para criar uma ação.

```9:27:src/main/java/com/andrade/todo_list_api/service/creation/ActionCreationFactory.java
@Component
public class ActionCreationFactory {

    private final List<ActionCreationStrategy> strategies;

    public ActionCreationFactory(List<ActionCreationStrategy> strategies) {
        this.strategies = strategies;
    }

    public Action create(ActionCreateRequest request) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(request))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No ActionCreationStrategy found for request"
                ))
                .create(request);
    }
}
```

**Como funciona:**
1. Recebe lista de todas as estratégias (Spring injeta automaticamente)
2. Filtra qual estratégia "suporta" a requisição (`supports()`)
3. Usa a primeira que encontrar
4. Chama `create()` dessa estratégia

#### SimpleActionCreationStrategy.java
Cria ação simples (sem fases).

```8:27:src/main/java/com/andrade/todo_list_api/service/creation/SimpleActionCreationStrategy.java
@Component
public class SimpleActionCreationStrategy implements ActionCreationStrategy {
    @Override
    public boolean supports(ActionCreateRequest request) {
        return request.getPhases() == null || request.getPhases().isEmpty();
    }

    @Override
    public Action create(ActionCreateRequest request) {
        Action action = new Action();
        action.setName(request.getName());
        action.setResponsible(request.getResponsible());
        action.setStartDate(request.getStartDate());
        action.setPlannedEndDate(request.getPlannedEndDate());
        action.setEffectiveEndDate(request.getEffectiveEndDate());
        action.setTotalCost(request.getTotalCost());
        action.setParticipants(request.getParticipants());

        return action;
    }
}
```

#### PhaseBasedActionCreationStrategy.java
Cria ação com fases e calcula totais automaticamente.

```14:38:src/main/java/com/andrade/todo_list_api/service/creation/PhaseBasedActionCreationStrategy.java
@Component
public class PhaseBasedActionCreationStrategy implements ActionCreationStrategy {

    private final ActionAggregationService aggregationService;

    @Override
    public boolean supports(ActionCreateRequest request) {
        return request.getPhases() != null && !request.getPhases().isEmpty();
    }

    @Override
    public Action create(ActionCreateRequest request) {

        Action action = new Action();
        action.setName(request.getName());

        var phases = request.getPhases().stream()
                .map(phaseCreateRequest -> toPhase(phaseCreateRequest, action))
                .toList();

        action.setPhases(phases);

        aggregationService.aggregate(action);

        return action;
    }
```

**Fluxo:**
1. Cria a Action
2. Converte cada `PhaseCreateRequest` em `Phase`
3. Chama `aggregationService.aggregate()` para calcular:
   - `totalCost` = soma dos custos das fases
   - `startDate` = menor data de início das fases
   - `plannedEndDate` = maior data planejada das fases
   - `effectiveEndDate` = maior data efetiva das fases

#### ActionAggregationService.java
Calcula valores agregados de uma ação baseado nas fases.

```14:43:src/main/java/com/andrade/todo_list_api/service/ActionAggregationService.java
    public void aggregate(Action action) {

        action.setTotalCost(
                action.getPhases().stream()
                        .map(Phase::getCost)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );

        action.setStartDate(
                action.getPhases().stream()
                        .map(Phase::getStartDate)
                        .min(LocalDate::compareTo)
                        .orElse(null)
        );

        action.setPlannedEndDate(
                action.getPhases().stream()
                        .map(Phase::getPlannedEndDate)
                        .max(LocalDate::compareTo)
                        .orElse(null)
        );

        action.setEffectiveEndDate(
                action.getPhases().stream()
                        .map(Phase::getEffectiveEndDate)
                        .filter(Objects::nonNull)
                        .max(LocalDate::compareTo)
                        .orElse(null)
        );
    }
```

**O que calcula:**
- **Total Cost**: Soma todos os custos das fases
- **Start Date**: Menor data de início
- **Planned End Date**: Maior data planejada
- **Effective End Date**: Maior data efetiva (só fases concluídas)

#### ExternalTodoService.java
Faz chamadas HTTP para API externa (dummyjson.com).

```8:32:src/main/java/com/andrade/todo_list_api/service/ExternalTodoService.java
@Service
public class ExternalTodoService {

    private final WebClient webClient;

    public ExternalTodoService(WebClient webClient) {
        this.webClient = webClient;
    }

    public TodoListResponseDTO getAllTodos() {
        return webClient.get()
                .uri("/todos")
                .retrieve()
                .bodyToMono(TodoListResponseDTO.class)
                .block();
    }

    public TodoItemDTO getTodoById(Long id) {
        return webClient.get()
                .uri("/todos/{id}", id)
                .retrieve()
                .bodyToMono(TodoItemDTO.class)
                .block();
    }
}
```

**Como funciona:**
- `WebClient` é injetado (configurado em `WebClientConfig`)
- Faz requisição GET para `https://dummyjson.com/todos`
- `.block()` = espera a resposta (programação reativa)

#### SeedService.java
Popula o banco de dados na inicialização.

**Já vimos anteriormente** - executa `@PostConstruct` quando a aplicação inicia.

---

### 💾 Repositories (Acesso ao Banco)

#### TaskRepository.java
Interface que estende `JpaRepository` - Spring cria implementação automaticamente.

```9:18:src/main/java/com/andrade/todo_list_api/repository/TaskRepository.java
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByOwnerId(Long ownerId);

    List<Task> findByParticipantsId(Long participantsId);

    List<Task> findByOwnerIdOrParticipantsId(Long ownerId, Long participantId);

    List<Task> findByDueDate(LocalDateTime dueDate);
}
```

**Como funciona:**
- `JpaRepository<Task, Long>`: Fornece métodos básicos (save, findAll, findById, delete, etc.)
- Métodos customizados seguem padrão de nomenclatura:
  - `findByOwnerId` → Spring gera SQL: `SELECT * FROM task WHERE owner_id = ?`
  - `findByOwnerIdOrParticipantsId` → `SELECT * FROM task WHERE owner_id = ? OR participant_id = ?`

**Métodos automáticos do JpaRepository:**
- `save(Task)` → INSERT ou UPDATE
- `findAll()` → SELECT * FROM task
- `findById(Long)` → SELECT * FROM task WHERE id = ?
- `delete(Task)` → DELETE FROM task WHERE id = ?

#### UserRepository.java
```7:9:src/main/java/com/andrade/todo_list_api/repository/UserRepository.java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
```

Interface simples - usa apenas métodos do JpaRepository.

---

### ⚙️ Configurações

#### WebClientConfig.java
Configura o cliente HTTP para chamadas externas.

```7:21:src/main/java/com/andrade/todo_list_api/config/WebClientConfig.java
@Configuration
public class WebClientConfig {

    /*
     registra um WebClient bean com base URL
     para dummyjson.com,
     reutilizável em serviços.
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl("https://dummyjson.com")
                .build();
    }
}
```

**O que faz:**
- `@Configuration`: Diz ao Spring que esta classe tem configurações
- `@Bean`: Cria um objeto `WebClient` e disponibiliza para injeção
- Todas as chamadas usarão `https://dummyjson.com` como base

---

### 🛡️ Tratamento de Erros

#### GlobalExceptionHandler.java
Captura exceções e retorna respostas HTTP apropriadas.

```12:32:src/main/java/com/andrade/todo_list_api/exception/GlobalExceptionHandler.java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).body(ex.getReason());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(msg);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleAll(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
}
```

**Como funciona:**
- `@RestControllerAdvice`: Intercepta exceções de todos os controllers
- `@ExceptionHandler`: Define qual método trata qual exceção
- Converte exceção em resposta HTTP apropriada

**Exemplos:**
- `ResponseStatusException` → Retorna status e mensagem da exceção
- `MethodArgumentNotValidException` → Retorna erros de validação (400 Bad Request)
- `Exception` (qualquer outra) → Retorna 500 Internal Server Error

---

## 🧪 Exemplos Práticos de Uso

### Exemplo 1: Criar uma Tarefa Simples

**Requisição:**
```http
POST http://localhost:8080/tasks
Content-Type: application/json

{
  "title": "Fazer compras",
  "description": "Comprar leite, pão e ovos",
  "status": "TODO",
  "ownerId": 1,
  "isPublic": false,
  "dueDate": "2025-12-25T10:00"
}
```

**Resposta:**
```json
HTTP 201 Created
{
  "id": 1,
  "title": "Fazer compras",
  "description": "Comprar leite, pão e ovos",
  "status": "TODO",
  "owner": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe"
  },
  "isPublic": false,
  "dueDate": "2025-12-25T10:00"
}
```

**O que acontece internamente:**
1. JSON é convertido em objeto `Task`
2. `TaskController.createTask()` recebe
3. `TaskService.createTask()` salva
4. `TaskRepository.save()` executa SQL INSERT
5. Tarefa é retornada com ID gerado

---

### Exemplo 2: Criar uma Ação com Fases

**Requisição:**
```http
POST http://localhost:8080/actions/create
Content-Type: application/json

{
  "name": "Desenvolver Sistema de Vendas",
  "responsible": {
    "id": 1,
    "name": "João Silva",
    "email": "joao@empresa.com"
  },
  "phases": [
    {
      "name": "Análise de Requisitos",
      "startDate": "2025-01-01",
      "plannedEndDate": "2025-01-15",
      "cost": 5000.00,
      "responsible": {
        "id": 1,
        "name": "João Silva",
        "email": "joao@empresa.com"
      }
    },
    {
      "name": "Desenvolvimento",
      "startDate": "2025-01-16",
      "plannedEndDate": "2025-02-28",
      "cost": 15000.00,
      "responsible": {
        "id": 2,
        "name": "Maria Santos",
        "email": "maria@empresa.com"
      }
    }
  ]
}
```

**Resposta:**
```json
HTTP 200 OK
{
  "id": 1,
  "name": "Desenvolver Sistema de Vendas",
  "startDate": "2025-01-01",
  "plannedEndDate": "2025-02-28",
  "totalCost": 20000.00,
  "phases": [
    {
      "id": 1,
      "phaseName": "Análise de Requisitos",
      "cost": 5000.00,
      ...
    },
    {
      "id": 2,
      "phaseName": "Desenvolvimento",
      "cost": 15000.00,
      ...
    }
  ]
}
```

**O que acontece:**
1. `ActionController.create()` recebe
2. `ActionService.create()` chama factory
3. `ActionCreationFactory` escolhe `PhaseBasedActionCreationStrategy`
4. Strategy cria Action e Phases
5. `ActionAggregationService.aggregate()` calcula:
   - `totalCost` = 5000 + 15000 = 20000
   - `startDate` = 2025-01-01 (menor)
   - `plannedEndDate` = 2025-02-28 (maior)
6. Salva tudo no banco

---

### Exemplo 3: Buscar Tarefas Visíveis

**Requisição:**
```http
GET http://localhost:8080/tasks
```

**Resposta:**
```json
HTTP 200 OK
[
  {
    "id": 1,
    "title": "Fazer compras",
    "status": "TODO",
    "isPublic": false,
    "ownerId": 1
  },
  {
    "id": 2,
    "title": "Reunião de equipe",
    "status": "DOING",
    "isPublic": true,
    "ownerId": 2
  }
]
```

---

## 🔍 Conceitos Importantes para Iniciantes

### 1. Injeção de Dependência (Dependency Injection)

**O que é?**
O Spring cria objetos automaticamente e os "injeta" onde são necessários.

**Exemplo:**
```java
@RestController
public class TaskController {
    private final TaskService taskService;  // ← Spring injeta aqui
    
    public TaskController(TaskService taskService) {
        this.taskService = taskService;  // ← Recebe o objeto criado pelo Spring
    }
}
```

**Por que usar?**
- Facilita testes (pode injetar mocks)
- Reduz acoplamento
- Spring gerencia o ciclo de vida dos objetos

### 2. Anotações do Spring

| Anotação | O que faz |
|----------|-----------|
| `@Service` | Marca classe como serviço (lógica de negócio) |
| `@Repository` | Marca classe como repositório (acesso a dados) |
| `@Controller` / `@RestController` | Marca classe como controller (recebe HTTP) |
| `@Autowired` | Injeta dependência automaticamente |
| `@Component` | Marca classe como componente do Spring |
| `@Configuration` | Marca classe como configuração |
| `@Bean` | Método que cria um objeto gerenciado pelo Spring |
| `@PostConstruct` | Método executado após construção do objeto |

### 3. JPA e Hibernate

**JPA (Java Persistence API):**
- Especificação Java para acesso a banco de dados
- Define como mapear classes Java para tabelas

**Hibernate:**
- Implementação do JPA
- Gera SQL automaticamente

**Anotações JPA:**
- `@Entity`: Classe é uma tabela
- `@Id`: Campo é chave primária
- `@GeneratedValue`: ID é gerado automaticamente
- `@ManyToOne`, `@OneToMany`, `@ManyToMany`: Relacionamentos

### 4. DTO (Data Transfer Object)

**O que é?**
Objeto usado para transferir dados entre camadas (não é entidade do banco).

**Por que usar?**
- Evita expor estrutura interna
- Permite formatar dados diferente
- Validação de entrada

**Exemplo:**
```java
// TaskDTO - usado na requisição
public class TaskDTO {
    private String title;
    private Long ownerId;
}

// Task - entidade do banco
@Entity
public class Task {
    @Id
    private Long id;
    private String title;
    @ManyToOne
    private User owner;
}
```

### 5. Padrão Strategy

**O que é?**
Define família de algoritmos e os torna intercambiáveis.

**No projeto:**
- `ActionCreationStrategy` (interface)
- `SimpleActionCreationStrategy` (implementação 1)
- `PhaseBasedActionCreationStrategy` (implementação 2)
- `ActionCreationFactory` (escolhe qual usar)

**Vantagem:**
- Fácil adicionar novas estratégias
- Código mais limpo e organizado

---

## 📝 Resumo da Sequência de Execução

### Quando a Aplicação Inicia:

```
1. Java executa main() em TodoListApiApplication
   ↓
2. SpringApplication.run() inicia o Spring
   ↓
3. Spring lê application.properties
   ↓
4. Spring procura classes com @Service, @Repository, @Controller
   ↓
5. Spring cria instâncias dessas classes (singletons)
   ↓
6. Spring injeta dependências (@Autowired, construtores)
   ↓
7. Spring executa métodos @PostConstruct (SeedService.seed())
   ↓
8. Servidor web inicia na porta 8080
   ↓
9. Aplicação pronta para receber requisições!
```

### Quando uma Requisição HTTP Chega:

```
1. Cliente envia HTTP request (ex: POST /tasks)
   ↓
2. Spring roteia para TaskController (baseado em @RequestMapping)
   ↓
3. TaskController recebe e valida dados
   ↓
4. TaskController chama TaskService
   ↓
5. TaskService executa lógica de negócio
   ↓
6. TaskService chama TaskRepository
   ↓
7. TaskRepository (JPA) gera SQL e executa no banco
   ↓
8. Resposta volta: Repository → Service → Controller
   ↓
9. Controller retorna JSON para o cliente
```

---

## 🎓 Próximos Passos para Aprendizado

1. **Estude Spring Boot básico:**
   - Anotações principais
   - Injeção de dependência
   - REST Controllers

2. **Aprenda JPA/Hibernate:**
   - Relacionamentos (@ManyToOne, etc.)
   - Queries customizadas
   - Transações

3. **Pratique:**
   - Adicione novos endpoints
   - Crie novas entidades
   - Implemente validações

4. **Explore:**
   - Testes unitários
   - Testes de integração
   - Documentação com Swagger

---

## 📚 Glossário

- **API REST**: Interface para comunicação entre sistemas via HTTP
- **Bean**: Objeto gerenciado pelo Spring
- **DTO**: Data Transfer Object - objeto para transferir dados
- **Entity**: Classe que representa uma tabela no banco
- **JPA**: Java Persistence API - padrão para acesso a dados
- **Repository**: Camada de acesso a dados
- **Service**: Camada de lógica de negócio
- **Controller**: Camada que recebe requisições HTTP
- **Injeção de Dependência**: Spring cria e fornece objetos automaticamente
- **Singleton**: Padrão onde existe apenas uma instância do objeto

---

## ✅ Conclusão

Esta documentação cobre todo o projeto de forma didática. Agora você entende:

- ✅ Como o sistema inicia
- ✅ Como as requisições são processadas
- ✅ O papel de cada classe
- ✅ Como os dados fluem entre camadas
- ✅ Conceitos importantes do Spring Boot

**Dica:** Leia o código junto com esta documentação. Experimente fazer requisições com Postman ou curl para ver tudo funcionando!

**Bons estudos! 🚀**

