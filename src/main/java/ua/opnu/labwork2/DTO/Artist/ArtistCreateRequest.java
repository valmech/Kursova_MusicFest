package ua.opnu.labwork2.DTO.Artist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public class ArtistCreateRequest {

    @NotBlank(message = "Поле є обов'язковим і не повинно складатися лише з пробілів")
    @Size(min = 2, max = 150, message = "Довжина має бути від 2 до 150 символів")
    @Schema(description = "Ім'я артиста або назва гурту", required = true, example = "The Rolling Stones")
    private String name;

    @NotBlank(message = "Поле є обов'язковим і не повинно складатися лише з пробілів")
    @Size(min = 2, max = 150, message = "Довжина має бути від 2 до 150 символів")
    @Schema(description = "Музичний жанр артиста (наприклад: рок, джаз, поп)", required = true, example = "рок")
    private String genre;

    @NotBlank(message = "Поле є обов'язковим і не повинно складатися лише з пробілів")
    @Size(min = 2, max = 150, message = "Довжина має бути від 2 до 150 символів")
    @Schema(description = "Країна походження артиста", required = true, example = "Великобританія")
    private String country;

    public ArtistCreateRequest() {
    }

    public ArtistCreateRequest(String name, String genre, String country) {
        this.name = name;
        this.genre = genre;
        this.country = country;
    }

    public String getName() {
        return name;
    }

    public String getGenre() {
        return genre;
    }

    public String getCountry() {
        return country;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
