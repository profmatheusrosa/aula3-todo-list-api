package com.andrade.todo_list_api.service.creation;

import com.andrade.todo_list_api.domain.Action;
import com.andrade.todo_list_api.domain.dto.request.ActionCreateRequest;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * FACTORY DE CRIAÇÃO DE AÇÕES - Padrão Factory + Strategy
 * 
 * Esta classe é responsável por ESCOLHER a estratégia correta para criar uma Action.
 * 
 * PADRÃO FACTORY:
 * - Centraliza a lógica de criação de objetos
 * - Esconde a complexidade de escolher qual estratégia usar
 * - Facilita adicionar novas estratégias no futuro
 * 
 * COMO FUNCIONA:
 * 1. Recebe ActionCreateRequest
 * 2. Itera sobre todas as estratégias disponíveis (Spring injeta automaticamente)
 * 3. Para cada estratégia, chama supports() para verificar se ela pode tratar a requisição
 * 4. Usa a primeira estratégia que retornar true em supports()
 * 5. Chama create() dessa estratégia
 * 
 * ESTRATÉGIAS DISPONÍVEIS:
 * - SimpleActionCreationStrategy: Se request.getPhases() == null ou vazio
 * - PhaseBasedActionCreationStrategy: Se request.getPhases() != null e não vazio
 * 
 * INJEÇÃO AUTOMÁTICA:
 * - Spring injeta List<ActionCreationStrategy> com TODAS as implementações
 * - Se você criar uma nova estratégia (@Component), ela será incluída automaticamente
 * 
 * EXEMPLO DE USO:
 * 
 * ActionCreateRequest request = new ActionCreateRequest();
 * request.setPhases(List.of(...)); // Tem fases
 * 
 * Action action = factory.create(request);
 * // Factory escolhe PhaseBasedActionCreationStrategy automaticamente
 */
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
