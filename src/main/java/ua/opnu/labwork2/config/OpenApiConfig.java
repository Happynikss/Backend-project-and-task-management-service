package ua.opnu.labwork2.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("REST API Системи управління завданнями (Task Manager)")
                        .version("1.0.0")
                        .description("REST API для автоматизації управління проєктами, завданнями, виконавцями та коментарями. " +
                                "Забезпечує повний CRUD для всіх сутностей, базову валідацію вхідних даних за допомогою DTO, " +
                                "контроль складних бізнес-правил на рівні сервісів та централізовану обробку помилок.")
                        .contact(new Contact()
                                .name("Кафедра комп'ютерних систем ОНПУ")
                                .email("9335107@stud.op.edu.ua")
                                .url("https://op.edu.ua"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://springdoc.org")));
    }
}