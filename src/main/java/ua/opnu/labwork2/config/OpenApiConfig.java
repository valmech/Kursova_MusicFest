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
                        .title("Backend-сервіс управління системою музичних фестивалів\n")
                        .version("1.0.0")
                        .description("REST API для автоматизації та управління інфраструктурою музичних фестивалів. "
                                + "Система забезпечує повний цикл організації подій: "
                                + "реєстрацію та менеджмент артистів, формування розкладу виступів (Performances) "
                                + "із контролем накладання часу, облік локацій/сцен (Stages) за їх місткістю, "
                                + "а також реєстрацію відвідувачів (Visitors) із валідацією унікальності даних.\n"
                                + "Технологічний стек: Java, Spring Boot (Web, Data JPA, Validation), "
                                + "PostgreSQL (pgAdmin), Springdoc OpenAPI, Maven.")
                        .contact(new Contact()
                                .name("ОНПУ, Кафедра Інформаційних систем та веб-технологій")
                                .email("9141254@stud.op.edu.ua")));
    }
}