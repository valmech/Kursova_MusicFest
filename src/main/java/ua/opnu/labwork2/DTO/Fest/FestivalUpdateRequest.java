package ua.opnu.labwork2.DTO.Fest;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public class FestivalUpdateRequest {

    @NotBlank(message = "Поле є обов'язковою і не повинна складатися лише з пробілів")
    @Size(min = 2, max = 150, message = "Довжина назви має бути від 2 до 150 символів")
    @Schema(description = "Оновлена назва фестивалю", required = true, example = "Kyiv Music Fest")
    private String name;

    @NotBlank(message = "Поле є обов'язковою і не повинна складатися лише з пробілів")
    @Size(min = 2, max = 150, message = "Довжина назви має бути від 2 до 150 символів")
    @Schema(description = "Оновлене місто проведення фестивалю", required = true, example = "Київ")
    private String city;

    @NotNull(message = "Дата початку є обов'язковою")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Оновлена дата початку фестивалю (рік-місяць-день)", required = true, example = "2026-08-01")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "Оновлена дата закінчення фестивалю (рік-місяць-день), може бути пустою якщо дата невідома", example = "2026-08-03")
    private LocalDate endDate;

    @AssertTrue(message = "Дата закінчення не може бути раніше за дату початку")
    public boolean isDateRangeValid() {
        if (startDate == null || endDate == null) {
            return true;
        }
        return !endDate.isBefore(startDate);
    }

    public FestivalUpdateRequest() {
    }

    public FestivalUpdateRequest(String name, String city, LocalDate startDate, LocalDate endDate) {
        this.name = name;
        this.city = city;
        this.startDate = startDate;
        this.endDate = endDate;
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

    public void setName(String name) {
        this.name = name;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
