package com.andrade.todo_list_api.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Classe que representa uma AÇÃO (Action) no sistema.
 * 
 * Uma Action é um projeto maior que pode ser dividido em FASES (Phases).
 * 
 * EXEMPLO DE USO:
 * Action: "Desenvolver Sistema de Vendas"
 *   Phase 1: "Análise de Requisitos" (custo: R$ 5.000)
 *   Phase 2: "Desenvolvimento" (custo: R$ 15.000)
 *   Phase 3: "Testes" (custo: R$ 3.000)
 * 
 * Total Cost será calculado automaticamente: R$ 23.000
 * 
 * RELACIONAMENTOS:
 * 
 * 1. @OneToMany private List<Phase> phases:
 *    - Uma Action tem muitas Phases
 *    - cascade = CascadeType.ALL: Quando salvar Action, salva Phases automaticamente
 *    - orphanRemoval = true: Se remover Action, remove Phases também
 *    - @JsonManagedReference: Evita loop infinito ao serializar JSON
 * 
 * 2. @ManyToOne private Employee responsible:
 *    - Muitas Actions podem ter o mesmo responsável
 * 
 * 3. @ManyToMany private Set<Employee> participants:
 *    - Uma Action pode ter muitos participantes
 *    - Usa Set (não List) para evitar duplicatas
 * 
 * CAMPOS CALCULADOS:
 * - totalCost: Soma dos custos de todas as fases (calculado por ActionAggregationService)
 * - startDate: Menor data de início das fases
 * - plannedEndDate: Maior data planejada das fases
 * - effectiveEndDate: Maior data efetiva das fases (quando realmente terminou)
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Action {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @ManyToOne
    @JoinColumn(name = "responsible_id")
    private Employee responsible;

    private LocalDate startDate;
    private LocalDate plannedEndDate;
    private LocalDate effectiveEndDate;
    private BigDecimal totalCost = BigDecimal.ZERO;

    @ManyToMany
    private Set<Employee> participants = new HashSet<>();

    @OneToMany(mappedBy = "action", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Phase> phases = new ArrayList<>();
}
