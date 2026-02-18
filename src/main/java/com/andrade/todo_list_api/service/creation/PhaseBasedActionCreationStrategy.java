package com.andrade.todo_list_api.service.creation;

import com.andrade.todo_list_api.domain.Action;
import com.andrade.todo_list_api.domain.Phase;
import com.andrade.todo_list_api.domain.dto.request.ActionCreateRequest;
import com.andrade.todo_list_api.domain.dto.request.PhaseCreateRequest;
import com.andrade.todo_list_api.service.ActionAggregationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;


/**
 * ESTRATÉGIA DE CRIAÇÃO COM FASES - Para ações COM fases
 * 
 * Esta estratégia é usada quando a requisição CONTÉM fases.
 * 
 * QUANDO É USADA:
 * - ActionCreateRequest.getPhases() != null
 * - E ActionCreateRequest.getPhases() não está vazio
 * 
 * O QUE FAZ:
 * 1. Cria a Action
 * 2. Converte cada PhaseCreateRequest em Phase
 * 3. Associa cada Phase à Action
 * 4. Chama ActionAggregationService para CALCULAR TOTAIS:
 *    - totalCost: Soma dos custos das fases
 *    - startDate: Menor data de início das fases
 *    - plannedEndDate: Maior data planejada das fases
 *    - effectiveEndDate: Maior data efetiva das fases
 * 5. Retorna Action criada com fases e totais calculados
 * 
 * EXEMPLO:
 * Request:
 * {
 *   "name": "Desenvolver Sistema",
 *   "phases": [
 *     { "name": "Análise", "cost": 5000, "startDate": "2025-01-01" },
 *     { "name": "Desenvolvimento", "cost": 15000, "startDate": "2025-01-15" }
 *   ]
 * }
 * 
 * Action criada:
 * - name: "Desenvolver Sistema"
 * - totalCost: 20000 (5000 + 15000) ← CALCULADO
 * - startDate: 2025-01-01 (menor) ← CALCULADO
 * - plannedEndDate: 2025-01-15 (maior) ← CALCULADO
 * - phases: [Phase("Análise"), Phase("Desenvolvimento")]
 */
@AllArgsConstructor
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

    private Phase toPhase(PhaseCreateRequest request, Action action) {

        Phase phase = new Phase();
        phase.setPhaseName(request.getName());
        phase.setResponsible(request.getResponsible());
        phase.setStartDate(request.getStartDate());
        phase.setPlannedEndDate(request.getPlannedEndDate());
        phase.setEffectiveEndDate(request.getEffectiveEndDate());
        phase.setCost(request.getCost());
        phase.setParticipants(request.getParticipants());
        phase.setAction(action);

        return phase;
    }

}
