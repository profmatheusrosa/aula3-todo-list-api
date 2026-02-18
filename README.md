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
├── DOCUMENTACAO_COMPLETA.md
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

1. **Inicialização da Aplicação**: A classe [`TodoListApiApplication.java`](src/main/java/com/andrade/todo_list_api/TodoListApiApplication.java) é o ponto de entrada da aplicação. Ela inicializa o contexto do Spring e configura os componentes necessários.

2. **Configuração de WebClient**: A classe [`WebClientConfig.java`](src/main/java/com/andrade/todo_list_api/config/WebClientConfig.java) configura o cliente HTTP que será utilizado para fazer chamadas a APIs externas.

3. **Controladores**: Os controladores ([`ActionController`](src/main/java/com/andrade/todo_list_api/controller/ActionController.java), [`ExternalTodoController`](src/main/java/com/andrade/todo_list_api/controller/ExternalTodoController.java), [`TaskController`](src/main/java/com/andrade/todo_list_api/controller/TaskController.java), [`UserController`](src/main/java/com/andrade/todo_list_api/controller/UserController.java)) gerenciam as requisições HTTP e interagem com os serviços para processar as operações de CRUD (Criar, Ler, Atualizar, Excluir).

4. **Serviços**: As classes de serviço ([`ActionService`](src/main/java/com/andrade/todo_list_api/service/ActionService.java), [`TaskService`](src/main/java/com/andrade/todo_list_api/service/TaskService.java), [`ExternalTodoService`](src/main/java/com/andrade/todo_list_api/service/ExternalTodoService.java), [`SeedService`](src/main/java/com/andrade/todo_list_api/service/SeedService.java), etc.) contêm a lógica de negócios e interagem com os repositórios para acessar os dados.

5. **Repositórios**: As classes de repositório ([`ActionRepository`](src/main/java/com/andrade/todo_list_api/repository/ActionRepository.java), [`TaskRepository`](src/main/java/com/andrade/todo_list_api/repository/TaskRepository.java), [`UserRepository`](src/main/java/com/andrade/todo_list_api/repository/UserRepository.java), etc.) são responsáveis pela comunicação com o banco de dados, utilizando Spring Data JPA.

6. **Modelos de Dados**: As classes de domínio ([`Action`](src/main/java/com/andrade/todo_list_api/domain/Action.java), [`Task`](src/main/java/com/andrade/todo_list_api/domain/Task.java), [`User`](src/main/java/com/andrade/todo_list_api/domain/User.java), [`Phase`](src/main/java/com/andrade/todo_list_api/domain/Phase.java), [`Employee`](src/main/java/com/andrade/todo_list_api/domain/Employee.java), etc.) representam as entidades do sistema e são utilizadas para transferir dados entre as camadas da aplicação.

## Sequência de Chamadas

- Quando um usuário faz uma requisição para criar uma nova tarefa, a chamada passa pelo [`TaskController`](src/main/java/com/andrade/todo_list_api/controller/TaskController.java), que invoca o [`TaskService`](src/main/java/com/andrade/todo_list_api/service/TaskService.java), que por sua vez utiliza o [`TaskRepository`](src/main/java/com/andrade/todo_list_api/repository/TaskRepository.java) para persistir a nova tarefa no banco de dados.

- Para obter a lista de tarefas, a requisição é processada pelo [`TaskController`](src/main/java/com/andrade/todo_list_api/controller/TaskController.java), que chama o [`TaskService`](src/main/java/com/andrade/todo_list_api/service/TaskService.java) para buscar as tarefas no [`TaskRepository`](src/main/java/com/andrade/todo_list_api/repository/TaskRepository.java) e retorna a lista ao usuário.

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
1. Java executa `main()` em [`TodoListApiApplication`](src/main/java/com/andrade/todo_list_api/TodoListApiApplication.java)
2. Spring Boot inicializa e lê configurações do [`application.properties`](src/main/resources/application.properties)
3. Spring cria instâncias de componentes (@Service, @Repository, @Controller)
4. Executa [`SeedService`](src/main/java/com/andrade/todo_list_api/service/SeedService.java) para popular banco com dados iniciais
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
2. Entender como o sistema inicia ([`TodoListApiApplication`](src/main/java/com/andrade/todo_list_api/TodoListApiApplication.java))
3. Estudar uma requisição simples (ex: criar tarefa) - veja [`TaskController`](src/main/java/com/andrade/todo_list_api/controller/TaskController.java) e [`TaskService`](src/main/java/com/andrade/todo_list_api/service/TaskService.java)
4. Explorar o código com os comentários explicativos

**Conceitos importantes abordados:**
- Injeção de Dependência
- Padrão Strategy (veja [`ActionCreationStrategy`](src/main/java/com/andrade/todo_list_api/service/creation/ActionCreationStrategy.java) e implementações)
- Padrão Factory (veja [`ActionCreationFactory`](src/main/java/com/andrade/todo_list_api/service/creation/ActionCreationFactory.java))
- REST APIs
- JPA/Hibernate
- Spring Boot Annotations

## 🚀 Sugestões de Melhorias Futuras

Esta seção lista melhorias que podem ser implementadas no futuro para expandir e aprimorar o projeto:

### Funcionalidades

- [ ] **Autenticação e Autorização**
  - Implementar JWT (JSON Web Tokens) para autenticação
  - Adicionar controle de acesso baseado em roles (admin, user)
  - Proteger endpoints com Spring Security

- [ ] **Validações Avançadas**
  - Adicionar validações customizadas usando Bean Validation
  - Validar formato de email, datas, etc.
  - Mensagens de erro mais descritivas

- [ ] **Filtros e Busca**
  - Implementar busca de tarefas por título, descrição
  - Filtros por status, data, dono
  - Paginação de resultados (usando Spring Data Pageable)

- [ ] **Notificações**
  - Enviar notificações quando tarefa está próxima do prazo
  - Notificar participantes quando tarefa é compartilhada
  - Integração com email ou sistema de notificações

- [ ] **Relatórios e Estatísticas**
  - Dashboard com estatísticas de tarefas
  - Relatório de produtividade por usuário
  - Gráficos de conclusão de tarefas

### Melhorias Técnicas

- [ ] **Testes**
  - Adicionar testes unitários para Services
  - Testes de integração para Controllers
  - Testes de Repository usando @DataJpaTest
  - Cobertura de código acima de 80%

- [ ] **Documentação da API**
  - Integrar Swagger/OpenAPI para documentação automática
  - Adicionar exemplos de requisições e respostas
  - Documentar todos os endpoints

- [ ] **Tratamento de Erros**
  - Criar DTOs específicos para respostas de erro
  - Adicionar códigos de erro customizados
  - Logging estruturado com níveis apropriados

- [ ] **Performance**
  - Implementar cache para consultas frequentes (Redis)
  - Otimizar queries N+1 usando @EntityGraph
  - Adicionar índices no banco de dados

- [ ] **Banco de Dados**
  - Migrar de H2 para PostgreSQL ou MySQL
  - Usar Flyway ou Liquibase para versionamento de schema
  - Implementar soft delete (marcar como deletado ao invés de remover)

- [ ] **Arquitetura**
  - Separar DTOs de request e response
  - Implementar mappers (MapStruct) para conversão de objetos
  - Adicionar camada de validação de negócio

### Integrações

- [ ] **APIs Externas**
  - Integração com calendários (Google Calendar, Outlook)
  - Sincronização com outras ferramentas de produtividade
  - Webhooks para notificar sistemas externos

- [ ] **Frontend**
  - Criar interface web (React, Vue ou Angular)
  - Aplicativo mobile (React Native ou Flutter)
  - PWA (Progressive Web App)

### DevOps

- [ ] **CI/CD**
  - Pipeline automatizado com GitHub Actions ou GitLab CI
  - Deploy automático em ambientes de staging/produção
  - Testes automatizados no pipeline

- [ ] **Containerização**
  - Dockerfile para containerizar a aplicação
  - Docker Compose para ambiente completo
  - Kubernetes para orquestração

- [ ] **Monitoramento**
  - Integração com ferramentas de monitoramento (Prometheus, Grafana)
  - Health checks e métricas customizadas
  - Alertas para erros e performance

### Segurança

- [ ] **Melhorias de Segurança**
  - Rate limiting para prevenir abuso
  - CORS configurado adequadamente
  - Validação de entrada para prevenir SQL injection
  - Sanitização de dados de entrada

### Qualidade de Código

- [ ] **Code Quality**
  - Integrar SonarQube para análise de código
  - Configurar checkstyle para padronização
  - Code reviews obrigatórios

- [ ] **Documentação**
  - Diagramas de arquitetura (PlantUML, Mermaid)
  - Documentação de decisões arquiteturais (ADRs)
  - Guias de contribuição

---

## 📄 Licença

Este é um projeto educacional para aprendizado.
