package com.andrade.todo_list_api.controller;


import com.andrade.todo_list_api.domain.Action;
import com.andrade.todo_list_api.domain.dto.request.ActionCreateRequest;
import com.andrade.todo_list_api.service.ActionService;
import org.springframework.web.bind.annotation.*;

/**
 * CONTROLLER DE AÇÕES
 * 
 * Gerencia requisições HTTP relacionadas a Actions (ações/projetos).
 * 
 * DIFERENÇA ENTRE TASK E ACTION:
 * - Task: Tarefa simples (ex: "Comprar leite")
 * - Action: Projeto maior que pode ter fases (ex: "Desenvolver Sistema de Vendas")
 * 
 * ENDPOINTS:
 * - POST /actions/create → Cria uma nova ação
 * 
 * FLUXO DE CRIAÇÃO:
 * 1. Recebe ActionCreateRequest (DTO) com dados da ação
 * 2. ActionService usa ActionCreationFactory para escolher estratégia
 * 3. Estratégia cria Action (simples ou com fases)
 * 4. Se tiver fases, ActionAggregationService calcula totais
 * 5. Salva no banco e retorna
 * 
 * PADRÃO STRATEGY:
 * - Se request tem fases → usa PhaseBasedActionCreationStrategy
 * - Se request não tem fases → usa SimpleActionCreationStrategy
 */
@RestController
@RequestMapping("/actions")
public class ActionController {

    private final ActionService service;

    public ActionController(ActionService service) {
        this.service = service;
    }

    /**
     * Endpoint para CRIAR uma nova ação.
     * 
     * ROTA: POST /actions/create
     * 
     * O QUE FAZ:
     * 1. Recebe ActionCreateRequest (DTO) com dados da ação
     * 2. Service escolhe estratégia apropriada (com ou sem fases)
     * 3. Cria a Action e salva no banco
     * 4. Retorna a Action criada
     * 
     * EXEMPLO DE REQUISIÇÃO (Ação Simples):
     * POST /actions/create
     * {
     *   "name": "Reunião de Planejamento",
     *   "responsible": { "id": 1, "name": "João" },
     *   "startDate": "2025-01-01",
     *   "plannedEndDate": "2025-01-05"
     * }
     * 
     * EXEMPLO DE REQUISIÇÃO (Ação com Fases):
     * POST /actions/create
     * {
     *   "name": "Desenvolver Sistema",
     *   "phases": [
     *     { "name": "Análise", "cost": 5000 },
     *     { "name": "Desenvolvimento", "cost": 15000 }
     *   ]
     * }
     * 
     * @param request DTO com dados da ação a ser criada
     * @return Action criada e salva no banco
     */
    @PostMapping("/create")
    public Action create(@RequestBody ActionCreateRequest request) {
        // Service usa factory para escolher estratégia e criar a ação
        return service.create(request);
    }
}
