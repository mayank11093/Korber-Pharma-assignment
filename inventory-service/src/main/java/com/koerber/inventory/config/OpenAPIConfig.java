package com.koerber.inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Inventory Service API")
                .version("1.0.0")
                .description("APIs to manage product batches, view available batches and reserve inventory"))
            .addTagsItem(new Tag().name("Inventory").description("Endpoints to query and update inventory (GET /inventory/{productId}, POST /inventory/update)"));
    }
}