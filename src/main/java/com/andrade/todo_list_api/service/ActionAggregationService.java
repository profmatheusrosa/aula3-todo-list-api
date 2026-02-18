package com.andrade.todo_list_api.service;

import com.andrade.todo_list_api.domain.Action;
import com.andrade.todo_list_api.domain.Phase;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * SERVICE DE AGREGAÇÃO DE AÇÕES
 * 
 * Esta classe calcula valores AGREGADOS de uma Action baseado nas suas Phases.
 * 
 * O QUE FAZ:
 * Quando uma Action tem fases, os valores totais são calculados automaticamente:
 * 
 * 1. TOTAL COST (Custo Total):
 *    - Soma de todos os custos das fases
 *    - Exemplo: Fase1 (R$ 5.000) + Fase2 (R$ 15.000) = R$ 20.000
 * 
 * 2. START DATE (Data de Início):
 *    - Menor data de início entre todas as fases
 *    - Exemplo: Fase1 (01/01) e Fase2 (15/01) → 01/01
 * 
 * 3. PLANNED END DATE (Data Planejada de Término):
 *    - Maior data planejada entre todas as fases
 *    - Exemplo: Fase1 (15/01) e Fase2 (28/02) → 28/02
 * 
 * 4. EFFECTIVE END DATE (Data Efetiva de Término):
 *    - Maior data efetiva entre fases que já terminaram
 *    - Só considera fases com effectiveEndDate != null
 *    - Exemplo: Fase1 (10/01) e Fase2 (null) → 10/01
 * 
 * QUANDO É CHAMADO:
 * - Automaticamente pela PhaseBasedActionCreationStrategy
 * - Após criar todas as fases, antes de salvar no banco
 * 
 * TÉCNICAS USADAS:
 * - Stream API: Para processar lista de fases
 * - reduce(): Para somar custos
 * - min()/max(): Para encontrar menor/maior data
 * - filter(): Para remover valores null
 */
@Service
public class ActionAggregationService {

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
}
