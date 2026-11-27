package ro.unibuc.carrental.config;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ro.unibuc.carrental.exception.ErrorResponse;

/**
 * Swagger documentation. springdoc replaces the Springfox Docket used in the course:
 * API docs at /v3/api-docs, Swagger UI at /swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI carRentalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Car Rental API")
                        .description("REST API for a car rental company: customers, fleet, rentals, payments "
                                + "and reviews")
                        .version("1.0.0"));
    }

    // All error responses (4xx) return an ErrorResponse body, built by GlobalExceptionHandler
    @Bean
    public OpenApiCustomizer errorResponseCustomizer() {
        return openApi -> {
            openApi.getComponents().addSchemas("ErrorResponse",
                    ModelConverters.getInstance().readAllAsResolvedSchema(ErrorResponse.class).schema);
            Content errorContent = new Content().addMediaType("application/json",
                    new MediaType().schema(new Schema<>().$ref("#/components/schemas/ErrorResponse")));
            openApi.getPaths().values().forEach(path -> path.readOperations().forEach(operation ->
                    operation.getResponses().forEach((code, response) -> {
                        if (code.startsWith("4")) {
                            response.setContent(errorContent);
                        }
                    })));
        };
    }
}
