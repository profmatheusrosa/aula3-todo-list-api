package com.andrade.todo_list_api.repository;

import com.andrade.todo_list_api.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REPOSITORY DE TAREFAS - Camada de Acesso a Dados
 * 
 * Esta interface é responsável por fazer operações no banco de dados relacionadas a Task.
 * 
 * O QUE É UM REPOSITORY?
 * - Camada de acesso a dados (Data Access Layer)
 * - Abstrai operações SQL
 * - Spring Data JPA cria implementação automaticamente
 * 
 * COMO FUNCIONA?
 * - Você declara métodos seguindo padrão de nomenclatura
 * - Spring gera SQL automaticamente
 * - Não precisa escrever código SQL manualmente
 * 
 * MÉTODOS HERDADOS DE JpaRepository:
 * - save(Task): Salva ou atualiza uma tarefa
 * - findAll(): Busca todas as tarefas
 * - findById(Long): Busca tarefa por ID
 * - delete(Task): Deleta uma tarefa
 * - count(): Conta quantas tarefas existem
 * 
 * MÉTODOS CUSTOMIZADOS:
 * - findByOwnerId: Busca tarefas de um dono específico
 * - findByParticipantsId: Busca tarefas onde usuário é participante
 * - findByOwnerIdOrParticipantsId: Busca tarefas onde usuário é dono OU participante
 * - findByDueDate: Busca tarefas com data específica
 * 
 * PADRÃO DE NOMENCLATURA:
 * - findBy + NomeDoCampo → Spring gera: SELECT * FROM task WHERE campo = ?
 * - findBy + Campo1 + Or + Campo2 → WHERE campo1 = ? OR campo2 = ?
 * 
 * EXEMPLO:
 * findByOwnerId(Long ownerId)
 * → Spring gera SQL: SELECT * FROM task WHERE owner_id = ?
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByOwnerId(Long ownerId);

    List<Task> findByParticipantsId(Long participantsId);

    List<Task> findByOwnerIdOrParticipantsId(Long ownerId, Long participantId);

    List<Task> findByDueDate(LocalDateTime dueDate);
}
