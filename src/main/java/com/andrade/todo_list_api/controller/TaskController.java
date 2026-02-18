/**
 * CONTROLLER DE TAREFAS
 * 
 * Esta classe é responsável por RECEBER requisições HTTP relacionadas a tarefas
 * e RETORNAR respostas apropriadas.
 * 
 * O QUE É UM CONTROLLER?
 * - É a camada que recebe requisições HTTP (GET, POST, PUT, DELETE)
 * - Valida dados de entrada
 * - Chama a camada de Service para executar lógica de negócio
 * - Retorna respostas HTTP (JSON, status codes)
 * 
 * ANOTAÇÕES:
 * - @RestController: Combina @Controller + @ResponseBody
 *   * @Controller: Marca como controller do Spring MVC
 *   * @ResponseBody: Converte retorno em JSON automaticamente
 * 
 * - @RequestMapping("/tasks"): Todas as rotas deste controller começam com "/tasks"
 *   * Exemplo: GET /tasks → chama getAllTasks()
 *   * Exemplo: POST /tasks → chama createTask()
 * 
 * INJEÇÃO DE DEPENDÊNCIA:
 * - @Autowired no construtor: Spring injeta automaticamente o TaskService
 * - TaskService é criado uma única vez (singleton) e reutilizado
 * 
 * ENDPOINTS DISPONÍVEIS:
 * - GET /tasks → Lista todas as tarefas
 * - POST /tasks → Cria uma nova tarefa
 * 
 * FLUXO DE UMA REQUISIÇÃO:
 * 1. Cliente envia: POST http://localhost:8080/tasks + JSON
 * 2. Spring roteia para este controller (baseado em @RequestMapping)
 * 3. Método createTask() recebe o JSON convertido em objeto Task
 * 4. Chama taskService.createTask(task) para executar lógica
 * 5. Service salva no banco via Repository
 * 6. Retorna ResponseEntity com status 201 Created e a tarefa criada
 * 7. Spring converte para JSON e envia para o cliente
 */
package com.andrade.todo_list_api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.andrade.todo_list_api.service.TaskService;
import com.andrade.todo_list_api.domain.Task;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    @Autowired
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Endpoint para LISTAR todas as tarefas.
     * 
     * ROTA: GET /tasks
     * 
     * O QUE FAZ:
     * 1. Recebe requisição GET sem parâmetros
     * 2. Chama service para buscar todas as tarefas do banco
     * 3. Retorna lista de tarefas com status 200 OK
     * 
     * @return ResponseEntity com lista de tarefas e status 200 OK
     */
    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        // Chama o service para buscar todas as tarefas
        List<Task> tasks = taskService.getAllTasks();
        // Retorna status 200 OK com a lista de tarefas
        return ResponseEntity.ok(tasks);
    }

    /**
     * Endpoint para CRIAR uma nova tarefa.
     * 
     * ROTA: POST /tasks
     * 
     * O QUE FAZ:
     * 1. Recebe requisição POST com JSON no corpo
     * 2. @RequestBody converte JSON automaticamente em objeto Task
     * 3. Chama service para salvar a tarefa
     * 4. Retorna a tarefa criada com status 201 Created
     * 
     * EXEMPLO DE REQUISIÇÃO:
     * POST /tasks
     * Content-Type: application/json
     * {
     *   "title": "Estudar Java",
     *   "description": "Ler documentação",
     *   "status": "TODO",
     *   "ownerId": 1
     * }
     * 
     * @param task Objeto Task criado a partir do JSON recebido
     * @return ResponseEntity com a tarefa criada e status 201 Created
     */
    @PostMapping
    public ResponseEntity<Task> createTask(@RequestBody Task task) {
        // Chama o service para salvar a nova tarefa no banco
        Task createdTask = taskService.createTask(task);
        // Retorna status 201 Created (recurso criado) com a tarefa
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    // Additional methods for updating and deleting tasks can be added here.
    // ...existing code...
}
