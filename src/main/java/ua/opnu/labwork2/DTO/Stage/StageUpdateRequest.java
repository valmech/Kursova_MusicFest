package ua.opnu.labwork2.DTO.Stage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class StageUpdateRequest {

    @NotBlank(message = "Назва сцени є обов'язковою і не повинна складатися лише з пробілів")
    @Size(min = 2, max = 150, message = "Довжина назви сцени має бути від 2 до 150 символів")
    private String name;

    @NotNull(message = "Місткість сцени є обов'язковою")
    @Positive(message = "Місткість сцени повинна бути додатним числом")
    private Integer capacity;

    @NotNull(message = "Ідентифікатор фестивалю є обов'язковим")
    @Positive(message = "Ідентифікатор фестивалю повинен бути додатним числом")
    private Long festivalId;

    public StageUpdateRequest() {
    }

    public StageUpdateRequest(String name, Integer capacity, Long festivalId) {
        this.name = name;
        this.capacity = capacity;
        this.festivalId = festivalId;
    }

    public String getName() {
        return name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Long getFestivalId() {
        return festivalId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public void setFestivalId(Long festivalId) {
        this.festivalId = festivalId;
    }
}
