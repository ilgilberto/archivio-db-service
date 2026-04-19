package info.mandarini.archivio.server.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI archivioOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Archivio DB API")
                        .description("API REST per la gestione delle immagini dell'archivio")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Gilberto Mandarini")));
    }
}