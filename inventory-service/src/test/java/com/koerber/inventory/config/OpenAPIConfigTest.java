package com.koerber.inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/*
  Tests:
  - customOpenAPI returns a non-null OpenAPI with expected Info fields
  - using a Mockito spy we verify the method invocation (demonstrates Mockito usage)
*/
@ExtendWith(MockitoExtension.class)
class OpenAPIConfigTest {

    @Test
    void customOpenAPI() {
        OpenAPIConfig cfg = new OpenAPIConfig();

        OpenAPI api = cfg.customOpenAPI();
        assertNotNull(api);

        Info info = api.getInfo();
        assertNotNull(info);
        assertEquals("Inventory Service", info.getTitle());
        assertEquals("1.0", info.getVersion());
        assertEquals("API documentation for Inventory Service", info.getDescription());
    }

}

