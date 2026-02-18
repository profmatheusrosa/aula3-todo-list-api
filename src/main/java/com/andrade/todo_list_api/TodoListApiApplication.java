package com.andrade.todo_list_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CLASSE PRINCIPAL DA APLICAÇÃO - PONTO DE ENTRADA
 * 
 * Esta é a primeira classe executada quando você roda a aplicação.
 * 
 * O QUE A ANOTAÇÃO @SpringBootApplication FAZ:
 * 1. @Configuration: Marca a classe como configuração do Spring
 * 2. @EnableAutoConfiguration: Habilita configuração automática do Spring Boot
 * 3. @ComponentScan: Faz o Spring procurar por componentes (@Service, @Repository, etc.)
 *    no pacote atual e subpacotes
 * 
 * O QUE ACONTECE QUANDO VOCÊ EXECUTA:
 * 
 * 1. Java procura pelo método main(String[] args)
 * 2. SpringApplication.run() inicia o Spring Boot:
 *    - Lê o arquivo application.properties
 *    - Procura e cria instâncias de classes com @Service, @Repository, @Controller
 *    - Configura o banco de dados (H2)
 *    - Inicia o servidor web embutido (geralmente na porta 8080)
 *    - Executa métodos @PostConstruct (como SeedService.seed())
 * 3. Aplicação fica rodando esperando requisições HTTP
 * 
 * COMO EXECUTAR:
 * - Via IDE: Clique com botão direito → Run 'TodoListApiApplication'
 * - Via Maven: mvn spring-boot:run
 * - Via JAR: java -jar target/todo-list-api-0.0.1-SNAPSHOT.jar
 * 
 * APÓS INICIAR:
 * - Servidor estará disponível em: http://localhost:8080
 * - Console H2 (banco de dados): http://localhost:8080/h2-console
 */
@SpringBootApplication
public class TodoListApiApplication {

	/**
	 * Método principal - ponto de entrada da aplicação Java.
	 * 
	 * @param args Argumentos da linha de comando (não usados neste projeto)
	 */
	public static void main(String[] args) {
		// Inicia a aplicação Spring Boot
		// TodoListApiApplication.class: Classe principal
		// args: Argumentos passados na execução
		SpringApplication.run(TodoListApiApplication.class, args);
	}

}
