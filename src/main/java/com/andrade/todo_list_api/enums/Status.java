package com.andrade.todo_list_api.enums;

/**
 * Enumeração que define os possíveis STATUS de uma tarefa.
 * 
 * ENUM: É um tipo especial em Java que define um conjunto fixo de constantes.
 * 
 * VALORES POSSÍVEIS:
 * - TODO: Tarefa ainda não iniciada (a fazer)
 * - DOING: Tarefa em andamento (fazendo)
 * - DONE: Tarefa concluída (feita)
 * 
 * EXEMPLO DE USO:
 * Task task = new Task();
 * task.setStatus(Status.TODO);  // Define status como "a fazer"
 * 
 * NO BANCO DE DADOS:
 * Como usamos @Enumerated(EnumType.STRING) na entidade Task,
 * o valor é salvo como string: "TODO", "DOING" ou "DONE"
 */
public enum Status {
    TODO,    // Tarefa ainda não iniciada
    DOING,   // Tarefa em andamento
    DONE     // Tarefa concluída
}
