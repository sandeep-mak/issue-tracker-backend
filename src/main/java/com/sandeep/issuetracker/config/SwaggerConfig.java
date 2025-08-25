package com.sandeep.issuetracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

/**
 * Swagger / OpenAPI configuration for Issue Tracker backend.
 *
 * Author: Sandeep Kumar Nanda
 */
@Configuration
public class SwaggerConfig {

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
            .components(new Components())
            .info(new Info()
                .title("Issue Tracker Backend API Documentation")
                .version("1.0")
                .termsOfService("https://github.com/sandeep-mak/issue-tracker-backend")
                .description(
                    "This is the REST API documentation for the Issue Tracker backend. " +
                        "It supports reporters, issues, and comments with status tracking.")
                .license(swaggerLicense())
                .contact(swaggerContact()));
    }

    private Contact swaggerContact() {
        Contact contact = new Contact();
        contact.setName("Sandeep Kumar Nanda");
        contact.setEmail("Sandeepnanda963@gmail.com");
        contact.setUrl("https://github.com/sandeep-mak/issue-tracker-backend");
        return contact;
    }

    private License swaggerLicense() {
        License license = new License();
        license.setName("Apache 2.0");
        license.setUrl("http://www.apache.org/licenses/LICENSE-2.0");
        license.setExtensions(Collections.emptyMap());
        return license;
    }

}
