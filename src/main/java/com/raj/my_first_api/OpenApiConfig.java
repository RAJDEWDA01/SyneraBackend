package com.raj.my_first_api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Synera Chat API",
                version = "1.0.0",
                description = "High-performance backend engine for the Synera messaging platform.",
                contact = @Contact(
                        name = "Raj"
                )
        )
)
public class OpenApiConfig {
    // We don't even need to put any code inside the class!
    // The annotations at the top do all the work.
}