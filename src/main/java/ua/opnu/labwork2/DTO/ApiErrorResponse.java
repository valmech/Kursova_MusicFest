package ua.opnu.labwork2.DTO;

import java.time.LocalDateTime;
import java.util.Map;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Уніфікована структура відповіді у разі виникнення помилки або невдалої валідації")
public record ApiErrorResponse(

        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> errors

) {
    // Переносимо анотації на методи-аксесори рекорду, щоб Swagger правильно їх зчитував

    @Override
    @Schema(description = "Час виникнення помилки у форматі ISO-8601", example = "2026-06-02T12:34:56")
    public LocalDateTime timestamp() {
        return timestamp;
    }

    @Override
    @Schema(description = "HTTP-статус відповіді (numeric)", example = "400")
    public int status() {
        return status;
    }

    @Override
    @Schema(description = "Короткий опис помилки (HTTP reason)", example = "Bad Request")
    public String error() {
        return error;
    }

    @Override
    @Schema(description = "Детальний текст помилки або повідомлення виключення", example = "Поле 'name' обов'язкове")
    public String message() {
        return message;
    }

    @Override
    @Schema(description = "Шлях запиту, який спричинив помилку", example = "/artists")
    public String path() {
        return path;
    }

    @Override
    @Schema(
            description = "Мапа полів валідації або інші деталі помилки у вигляді key-value",
            example = "{\"name\":\"must not be blank\"}"
    )
    public Map<String, String> errors() {
        return errors;
    }
}