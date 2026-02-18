package com.andrade.todo_list_api.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Classe que representa um USUÁRIO do sistema.
 * 
 * Esta é uma ENTIDADE JPA, ou seja, ela representa uma tabela no banco de dados.
 * 
 * ANOTAÇÕES EXPLICADAS:
 * - @Entity: Diz ao JPA/Hibernate que esta classe é uma entidade (tabela no banco)
 * - @Table(name = "users"): Define o nome da tabela no banco como "users"
 * - @Data (Lombok): Gera automaticamente:
 *   * Getters e Setters para todos os campos
 *   * toString(), equals(), hashCode()
 *   * Construtor com todos os campos obrigatórios (se usar @RequiredArgsConstructor)
 * 
 * RELACIONAMENTOS:
 * - Um User pode ser dono de várias Tasks (relacionamento @ManyToOne em Task)
 * - Um User pode participar de várias Tasks (relacionamento @ManyToMany em Task)
 * 
 * OBSERVAÇÃO: O ID não usa @GeneratedValue porque mantemos o ID do DummyJSON
 * para facilitar o seed (população inicial) de dados.
 */
@Entity
@Table(name = "users")
@Data
public class User {

    @Id
    private Long id;
    /// / mantemos o id do DummyJSON para facilitar o seed
    private String firstName;
    private String lastName;
    private String email;
}
