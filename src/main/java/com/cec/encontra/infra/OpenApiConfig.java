package com.cec.encontra.infra;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Encontra CEC API",
                version = "1.0.0",
                description = "API REST do sistema escolar de Achados e Perdidos do CEC (categorias, locais, itens e devoluções)."
        )
)
public class OpenApiConfig {
}
