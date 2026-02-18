package com.andrade.todo_list_api.domain;

import com.andrade.todo_list_api.enums.Status;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa uma TAREFA (Task) no sistema.
 * 
 * Esta é a entidade principal do sistema de Todo List.
 * 
 * RELACIONAMENTOS EXPLICADOS:
 * 
 * 1. @ManyToOne private User owner:
 *    - Muitas tarefas podem pertencer a um usuário
 *    - Exemplo: João pode ter 10 tarefas
 *    - No banco: coluna "owner_id" na tabela "task"
 * 
 * 2. @ManyToMany private List<User> participants:
 *    - Uma tarefa pode ter muitos participantes
 *    - Um usuário pode participar de muitas tarefas
 *    - Exemplo: Tarefa "Reunião" tem participantes [João, Maria, Pedro]
 *    - No banco: cria tabela intermediária "task_participants" com:
 *      * task_id (referência à task)
 *      * user_id (referência ao user)
 * 
 * ANOTAÇÕES:
 * - @GeneratedValue(strategy = GenerationType.IDENTITY): ID é gerado automaticamente pelo banco
 * - @Column(length = 2000): Limita descrição a 2000 caracteres
 * - @Enumerated(EnumType.STRING): Salva o enum como string ("TODO", "DOING", "DONE") no banco
 * 
 * CAMPOS:
 * - status: Estado da tarefa (TODO, DOING, DONE)
 * - isPublic: Se true, qualquer usuário pode ver; se false, só dono e participantes
 * - dueDate: Data e hora limite para conclusão da tarefa
 */
@Entity
@Data
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(length = 2000)
    private String description;
    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    private Status status;
    private boolean isPublic;

    @ManyToOne
    private User owner;

    @ManyToMany
    @JoinTable(name = "task_participants",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private List<User> participants = new ArrayList<>();
}
