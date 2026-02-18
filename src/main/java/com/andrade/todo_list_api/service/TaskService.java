package com.andrade.todo_list_api.service;

import com.andrade.todo_list_api.domain.Task;
import com.andrade.todo_list_api.domain.User;
import com.andrade.todo_list_api.domain.dto.TaskDTO;
import com.andrade.todo_list_api.domain.dto.response.TaskResponse;
import com.andrade.todo_list_api.enums.Status;
import com.andrade.todo_list_api.repository.TaskRepository;
import com.andrade.todo_list_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * SERVICE DE TAREFAS - Camada de Lógica de Negócio
 * 
 * Esta classe contém TODA a lógica de negócio relacionada a tarefas.
 * 
 * O QUE É UM SERVICE?
 * - Camada intermediária entre Controller e Repository
 * - Contém regras de negócio, validações, cálculos
 * - NÃO conhece HTTP (isso é responsabilidade do Controller)
 * - NÃO conhece SQL (isso é responsabilidade do Repository)
 * 
 * RESPONSABILIDADES DESTE SERVICE:
 * 
 * 1. VALIDAÇÕES:
 *    - Verifica se o dono existe
 *    - Valida formato de data
 *    - Verifica conflitos de agenda
 * 
 * 2. REGRAS DE NEGÓCIO:
 *    - Visibilidade: tarefa pública vs privada
 *    - Permissões: só dono pode atualizar/deletar
 *    - Conflitos: não permite duas tarefas no mesmo horário
 * 
 * 3. TRANSFORMAÇÕES:
 *    - Converte TaskDTO → Task (entidade)
 *    - Converte Task → TaskResponse (DTO de resposta)
 * 
 * INJEÇÃO DE DEPENDÊNCIA:
 * - @RequiredArgsConstructor (Lombok): Cria construtor com todos os campos final
 * - Spring injeta automaticamente TaskRepository e UserRepository
 * 
 * MÉTODOS PRINCIPAIS:
 * - create(): Cria tarefa com validações
 * - listVisible(): Lista tarefas visíveis para um usuário
 * - update(): Atualiza tarefa (só dono)
 * - delete(): Deleta tarefa (só dono)
 * - share(): Compartilha tarefa com outros usuários
 */
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    private LocalDateTime parseDueDate(String s) {
        if (s == null)
            return null;
        try {
            return LocalDateTime.parse(s);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dueDate must be ISO-8601 e.g. 2025-12-01T15:30");
        }
    }

    private TaskResponse toResponse(Task t) {
        TaskResponse r = new TaskResponse();
        r.setId(t.getId());
        r.setTitle(t.getTitle());
        r.setDescription(t.getDescription());
        r.setDueDate(t.getDueDate());
        r.setStatus(t.getStatus().name());
        r.setPublic(t.isPublic());
        r.setOwnerId(t.getOwner() != null ? t.getOwner().getId() : null);
        r.setParticipantIds(t.getParticipants().stream().map(User::getId).collect(Collectors.toList()));
        return r;
    }

    /**
     * Lista tarefas VISÍVEIS para um usuário específico.
     * 
     * REGRAS DE VISIBILIDADE:
     * Uma tarefa é visível se:
     * 1. É pública (isPublic = true) → qualquer um pode ver
     * 2. O usuário é o DONO da tarefa
     * 3. O usuário é PARTICIPANTE da tarefa
     * 
     * EXEMPLO:
     * - Tarefa 1: pública → visível para todos
     * - Tarefa 2: privada, dono = João → visível só para João
     * - Tarefa 3: privada, participantes = [Maria, Pedro] → visível para Maria e Pedro
     * 
     * @param userId ID do usuário que está fazendo a requisição
     * @return Lista de TaskResponse com tarefas visíveis para o usuário
     */
    public List<TaskResponse> listVisible(Long userId) {
        List<Task> all = taskRepository.findAll();
        return all.stream().filter(t -> {
            if (t.isPublic())
                return true;
            if (t.getOwner() != null && t.getOwner().getId().equals(userId))
                return true;
            return t.getParticipants().stream().anyMatch(u -> u.getId().equals(userId));
        }).map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Cria uma nova tarefa com validações e regras de negócio.
     * 
     * FLUXO DE EXECUÇÃO:
     * 1. Valida se o dono existe no banco
     * 2. Cria objeto Task a partir do DTO
     * 3. Adiciona participantes (se fornecidos)
     * 4. Verifica CONFLITOS DE AGENDA:
     *    - Não permite duas tarefas no mesmo horário (dueDate) para o mesmo usuário
     *    - Verifica conflitos para o dono
     *    - Verifica conflitos para cada participante
     * 5. Salva no banco
     * 6. Retorna TaskResponse (DTO de resposta)
     * 
     * VALIDAÇÕES:
     * - Dono deve existir (senão lança exceção 400 Bad Request)
     * - Data deve estar no formato ISO-8601 (ex: 2025-12-01T15:30)
     * - Status deve ser válido (TODO, DOING, DONE)
     * 
     * CONFLITOS DE AGENDA:
     * Se duas tarefas têm o mesmo dueDate para o mesmo usuário (dono ou participante),
     * lança exceção 409 Conflict.
     * 
     * @param dto DTO com dados da tarefa a ser criada
     * @return TaskResponse com a tarefa criada
     * @throws ResponseStatusException se dono não existe ou há conflito de agenda
     */
    public TaskResponse create(TaskDTO dto) {
        // Valida se o dono existe no banco
        // orElseThrow: se não encontrar, lança exceção
        User owner = userRepository.findById(dto.getOwnerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "owner not found"));

        Task t = new Task();
        t.setTitle(dto.getTitle());
        t.setDescription(dto.getDescription());
        t.setDueDate(parseDueDate(dto.getDueDate()));
        t.setStatus(Status.valueOf(dto.getStatus()));
        t.setPublic(dto.isPublic());
        t.setOwner(owner);

        // add participants if provided
        if (dto.getParticipantIds() != null) {
            for (Long pid : dto.getParticipantIds()) {
                userRepository.findById(pid).ifPresent(t.getParticipants()::add);
            }
        }

        // Verifica conflitos de agenda antes de salvar
        // Não permite duas tarefas no mesmo horário para o mesmo usuário
        if (t.getDueDate() != null) {
            for (Long pid : t.getParticipants().stream().map(User::getId).toList()) {
                List<Task> userTasks = taskRepository.findByOwnerIdOrParticipantsId(pid, pid);
                for (Task existing : userTasks) {
                    if (existing.getDueDate() != null && existing.getDueDate().equals(t.getDueDate())) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Conflito de agenda para usuário " + pid);
                    }
                }
            }
            // also check owner
            List<Task> ownerTasks = taskRepository.findByOwnerIdOrParticipantsId(owner.getId(), owner.getId());
            for (Task existing : ownerTasks) {
                if (existing.getDueDate() != null && existing.getDueDate().equals(t.getDueDate())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflito de agenda para owner");
                }
            }
        }

        Task saved = taskRepository.save(t);
        return toResponse(saved);
    }

    public TaskResponse getById(Long id, Long requesterId) {
        Task t = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "task not found"));
        // visibility check
        if (!t.isPublic()) {
            boolean ok = (t.getOwner() != null && t.getOwner().getId().equals(requesterId))
                    || t.getParticipants().stream().anyMatch(u -> u.getId().equals(requesterId));
            if (!ok)
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "not allowed to view task");
        }
        return toResponse(t);
    }

    public TaskResponse update(Long id, Long requesterId, TaskDTO dto) {
        Task t = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "task not found"));

        // only owner can update
        if (t.getOwner() == null || !t.getOwner().getId().equals(requesterId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "only owner can update");
        }

        t.setTitle(dto.getTitle());
        t.setDescription(dto.getDescription());
        t.setDueDate(parseDueDate(dto.getDueDate()));
        t.setStatus(Status.valueOf(dto.getStatus()));
        t.setPublic(dto.isPublic());

        // replace participants
        t.getParticipants().clear();
        if (dto.getParticipantIds() != null) {
            for (Long pid : dto.getParticipantIds()) {
                userRepository.findById(pid).ifPresent(t.getParticipants()::add);
            }
        }

        // conflict check similar to create
        if (t.getDueDate() != null) {
            for (Long pid : t.getParticipants().stream().map(User::getId).toList()) {
                List<Task> userTasks = taskRepository.findByOwnerIdOrParticipantsId(pid, pid);
                for (Task existing : userTasks) {
                    if (!existing.getId().equals(t.getId()) && existing.getDueDate() != null
                            && existing.getDueDate().equals(t.getDueDate())) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Conflito de agenda para usuário " + pid);
                    }
                }
            }
            // owner
            List<Task> ownerTasks = taskRepository.findByOwnerIdOrParticipantsId(t.getOwner().getId(),
                    t.getOwner().getId());
            for (Task existing : ownerTasks) {
                if (!existing.getId().equals(t.getId()) && existing.getDueDate() != null
                        && existing.getDueDate().equals(t.getDueDate())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflito de agenda para owner");
                }
            }
        }

        Task saved = taskRepository.save(t);
        return toResponse(saved);
    }

    public void delete(Long id, Long requesterId) {
        Task t = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "task not found"));
        if (t.getOwner() == null || !t.getOwner().getId().equals(requesterId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "only owner can delete");
        }
        taskRepository.delete(t);
    }

    public TaskResponse share(Long id, Long requesterId, java.util.List<Long> participantIds) {
        Task t = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "task not found"));
        if (t.getOwner() == null || !t.getOwner().getId().equals(requesterId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "only owner can share");
        }
        for (Long pid : participantIds) {
            userRepository.findById(pid).ifPresent(u -> {
                if (!t.getParticipants().contains(u))
                    t.getParticipants().add(u);
            });
        }
        Task saved = taskRepository.save(t);
        return toResponse(saved);
    }

    // Compatibility methods for TaskController
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task createTask(Task task) {
        return taskRepository.save(task);
    }
}
