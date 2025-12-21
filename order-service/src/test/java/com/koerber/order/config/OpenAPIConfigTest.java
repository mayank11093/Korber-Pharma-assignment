package com.koerber.order.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class OpenAPIConfigTest {

    @Test
    void customOpenAPI() {
        OpenAPIConfig cfg = new OpenAPIConfig();

        OpenAPI api = cfg.customOpenAPI();
        assertNotNull(api);

        Info info = api.getInfo();
        assertNotNull(info);
        assertEquals("Order Service", info.getTitle());
        assertEquals("1.0", info.getVersion());
        assertEquals("API documentation for Order Service", info.getDescription());
    }

}

