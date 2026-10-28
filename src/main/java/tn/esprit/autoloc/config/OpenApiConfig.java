
package tn.esprit.autoloc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AutoLoc - API REST")
                        .version("1.0.0")
                        .description(
                                "API REST de gestion des agences, véhicules, "
                                        + "clients, réservations, contrats et paiements."
                        )
                        .contact(new Contact()
                                .name("Équipe AutoLoc")));
    }
}
