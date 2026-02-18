package com.andrade.todo_list_api.service;

import com.andrade.todo_list_api.domain.Action;
import com.andrade.todo_list_api.domain.dto.request.ActionCreateRequest;
import com.andrade.todo_list_api.repository.ActionRepository;
import com.andrade.todo_list_api.service.creation.ActionCreationFactory;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * SERVICE DE AÇÕES - Lógica de Negócio para Actions
 * 
 * Esta classe gerencia a criação de Actions usando o padrão STRATEGY.
 * 
 * PADRÃO STRATEGY:
 * - Dependendo do tipo de requisição (com ou sem fases), usa estratégia diferente
 * - ActionCreationFactory escolhe a estratégia apropriada
 * - Estratégias disponíveis:
 *   * SimpleActionCreationStrategy: Para ações sem fases
 *   * PhaseBasedActionCreationStrategy: Para ações com fases
 * 
 * FLUXO DE CRIAÇÃO:
 * 1. Recebe ActionCreateRequest (DTO)
 * 2. ActionCreationFactory analisa a requisição
 * 3. Factory escolhe estratégia apropriada
 * 4. Estratégia cria a Action (e fases, se houver)
 * 5. Se tiver fases, ActionAggregationService calcula totais
 * 6. Salva no banco via Repository
 * 
 * VANTAGENS DO PADRÃO STRATEGY:
 * - Fácil adicionar novas estratégias (ex: ActionWithMilestonesStrategy)
 * - Código mais limpo e organizado
 * - Cada estratégia tem responsabilidade única
 */
@Service
@AllArgsConstructor
public class ActionService {

    private final ActionRepository actionRepository;
    private final ActionCreationFactory actionCreationFactory;

    /**
     * Cria uma nova Action usando o padrão Strategy.
     * 
     * O QUE ACONTECE:
     * 1. Factory analisa a requisição
     * 2. Escolhe estratégia apropriada (simples ou com fases)
     * 3. Estratégia cria a Action
     * 4. Salva no banco
     * 
     * @param request DTO com dados da ação a ser criada
     * @return Action criada e salva no banco
     */
    public Action create(ActionCreateRequest request) {
        // Factory escolhe estratégia e cria a Action
        Action action = actionCreationFactory.create(request);
        // Salva no banco de dados
        return actionRepository.save(action);
    }


}
