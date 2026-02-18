package com.andrade.todo_list_api.service.creation;

import com.andrade.todo_list_api.domain.Action;
import com.andrade.todo_list_api.domain.dto.request.ActionCreateRequest;

/**
 * INTERFACE DE ESTRATÉGIA DE CRIAÇÃO DE AÇÕES - Padrão Strategy
 * 
 * Esta interface define o contrato que todas as estratégias de criação devem seguir.
 * 
 * PADRÃO STRATEGY:
 * - Define família de algoritmos intercambiáveis
 * - Permite escolher algoritmo em tempo de execução
 * - Facilita adicionar novos algoritmos sem modificar código existente
 * 
 * MÉTODOS:
 * 
 * 1. supports(ActionCreateRequest request):
 *    - Verifica se esta estratégia pode tratar a requisição
 *    - Retorna true se pode, false caso contrário
 *    - Exemplo: SimpleActionCreationStrategy retorna true se não tem fases
 * 
 * 2. create(ActionCreateRequest request):
 *    - Cria a Action usando a lógica específica desta estratégia
 *    - Cada estratégia implementa sua própria lógica
 *    - Retorna Action criada (mas ainda não salva no banco)
 * 
 * IMPLEMENTAÇÕES:
 * - SimpleActionCreationStrategy: Cria ação simples (sem fases)
 * - PhaseBasedActionCreationStrategy: Cria ação com fases e calcula totais
 * 
 * VANTAGENS:
 * - Fácil adicionar nova estratégia: só criar nova classe implementando esta interface
 * - Código mais limpo: cada estratégia tem responsabilidade única
 * - Testável: pode testar cada estratégia isoladamente
 */
public interface ActionCreationStrategy {

    boolean supports(ActionCreateRequest request);

    Action create(ActionCreateRequest request);
}
