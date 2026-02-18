package com.andrade.todo_list_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * CLASSE DE CONFIGURAÇÃO - Configura o WebClient para chamadas HTTP
 * 
 * O QUE É WebClient?
 * - Cliente HTTP reativo do Spring para fazer chamadas a APIs externas
 * - Similar ao RestTemplate, mas usando programação reativa (WebFlux)
 * 
 * O QUE ESTA CLASSE FAZ:
 * 1. @Configuration: Diz ao Spring que esta classe contém configurações
 * 2. @Bean: Cria um objeto WebClient e disponibiliza para injeção em outras classes
 * 3. Configura a URL base como "https://dummyjson.com"
 * 
 * COMO É USADO:
 * - Outras classes (como ExternalTodoService, SeedService) recebem este WebClient
 *   via injeção de dependência
 * - Todas as chamadas HTTP usarão automaticamente a URL base configurada
 * 
 * EXEMPLO DE USO EM OUTRAS CLASSES:
 * 
 * @Service
 * public class ExternalTodoService {
 *     private final WebClient webClient;  // ← Spring injeta o WebClient criado aqui
 *     
 *     public void buscarDados() {
 *         webClient.get()
 *             .uri("/users")  // URL completa será: https://dummyjson.com/users
 *             .retrieve()
 *             .bodyToMono(UserListResponse.class)
 *             .block();
 *     }
 * }
 * 
 * VANTAGENS:
 * - Centraliza configuração do cliente HTTP
 * - Reutilizável em toda a aplicação
 * - Fácil de mudar a URL base se necessário
 */
@Configuration
public class WebClientConfig {

    /**
     * Cria e configura um WebClient com URL base para a API DummyJSON.
     * 
     * @return WebClient configurado e pronto para uso
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .baseUrl("https://dummyjson.com")  // URL base para todas as requisições
                .build();
    }
}
