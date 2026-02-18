package com.andrade.todo_list_api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Classe que representa uma FASE (Phase) dentro de uma Action.
 * 
 * Uma Phase é uma etapa de uma Action maior.
 * 
 * EXEMPLO:
 * Action: "Construir Casa"
 *   Phase 1: "Fundação" (custo: R$ 50.000, responsável: Engenheiro A)
 *   Phase 2: "Estrutura" (custo: R$ 100.000, responsável: Engenheiro B)
 *   Phase 3: "Acabamento" (custo: R$ 80.000, responsável: Engenheiro C)
 * 
 * RELACIONAMENTOS:
 * 
 * 1. @ManyToOne private Action action:
 *    - Muitas Phases pertencem a uma Action
 *    - optional = false: Phase SEMPRE precisa ter uma Action
 *    - @JsonBackReference: Evita loop infinito no JSON (lado oposto de @JsonManagedReference)
 * 
 * 2. @ManyToMany private Set<Employee> participants:
 *    - Uma Phase pode ter muitos participantes
 *    - Cria tabela intermediária "phase_participants"
 * 
 * DIFERENÇA ENTRE DATAS:
 * - startDate: Quando a fase começou
 * - plannedEndDate: Quando deveria terminar (planejado)
 * - effectiveEndDate: Quando realmente terminou (pode ser diferente do planejado)
 * 
 * CUSTO:
 * - cost: Custo individual desta fase
 * - O custo total da Action é a soma de todos os custos das fases
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Phase {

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
}
