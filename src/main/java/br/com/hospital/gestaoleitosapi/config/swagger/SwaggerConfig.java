package br.com.hospital.gestaoleitosapi.config.swagger;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import jakarta.annotation.PostConstruct;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;
import java.time.YearMonth;

@Configuration
public class SwaggerConfig {

    @PostConstruct
    public void init() {
        SpringDocUtils.getConfig()
            .replaceWithSchema(
                LocalTime.class,
                new StringSchema()
                    .format("time")
                    .example("14:30:00")
            )
            .replaceWithSchema(
                YearMonth.class,
                new StringSchema()
                    .pattern("^\\d{4}-\\d{2}$")
                    .example("2026-06")
            );
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Gestão de Leitos API")
                .description("API para gestão de leitos")
                .version("1.0.0"));
    }
}
