package ua.opnu.labwork2.DTO.Fest;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public class FestivalResponse {
    @Schema(description = "Унікальний ідентифікатор фестивалю", example = "10")
    private Long id;

    @Schema(description = "Назва фестивалю", example = "Kyiv Music Fest")
    private String name;

    @Schema(description = "Місто проведення фестивалю", example = "Київ")
    private String city;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата початку фестивалю (рік-місяць-день)", example = "2026-08-01")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Дата закінчення фестивалю (рік-місяць-день)", example = "2026-08-03")
    private LocalDate endDate;

    public FestivalResponse() {
    }

    public FestivalResponse(Long id, String name, String city, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
