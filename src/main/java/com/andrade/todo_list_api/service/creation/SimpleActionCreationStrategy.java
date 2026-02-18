package com.andrade.todo_list_api.service.creation;

import com.andrade.todo_list_api.domain.Action;
import com.andrade.todo_list_api.domain.dto.request.ActionCreateRequest;
import org.springframework.stereotype.Component;

/**
 * ESTRATÉGIA DE CRIAÇÃO SIMPLES - Para ações SEM fases
 * 
 * Esta estratégia é usada quando a requisição NÃO contém fases.
 * 
 * QUANDO É USADA:
 * - ActionCreateRequest.getPhases() == null
 * - OU ActionCreateRequest.getPhases().isEmpty()
 * 
 * O QUE FAZ:
 * 1. Cria uma Action simples
 * 2. Copia dados diretamente do request
 * 3. Não calcula totais (usa valores do request)
 * 4. Retorna Action criada
 * 
 * EXEMPLO:
 * Request:
 * {
 *   "name": "Reunião de Planejamento",
 *   "responsible": { "id": 1 },
 *   "startDate": "2025-01-01",
 *   "totalCost": 1000.00
 * }
 * 
 * Action criada:
 * - name: "Reunião de Planejamento"
 * - responsible: Employee(id=1)
 * - startDate: 2025-01-01
 * - totalCost: 1000.00 (usa valor do request)
 * - phases: [] (vazio)
 */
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

