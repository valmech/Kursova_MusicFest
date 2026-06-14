package ua.opnu.labwork2.DTO.Artist;

import io.swagger.v3.oas.annotations.media.Schema;

public class ArtistResponse {
    @Schema(description = "Унікальний ідентифікатор артиста", example = "1")
    private Long id;

    @Schema(description = "Ім'я артиста або назва гурту", example = "The Rolling Stones")
    private String name;

    @Schema(description = "Музичний жанр артиста", example = "рок")
    private String genre;

    @Schema(description = "Країна походження артиста", example = "Великобританія")
    private String country;

    public ArtistResponse() {
    }

    public ArtistResponse(Long id, String name, String genre, String country) {
        this.id = id;
        this.name = name;
        this.genre = genre;
        this.country = country;
    }

    public Long getId() {
        return id;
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

    public void setId(Long id) {
        this.id = id;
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
