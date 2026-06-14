package ua.opnu.labwork2.DTO.Performance;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public class PerformanceUpdateRequest {

    @NotNull(message = "Час виступу є обов'язковим")
    @Future(message = "Час виступу не може бути у минулому")
    private LocalDateTime performanceTime;

    @NotNull(message = "Тривалість виступу є обов'язковою")
    @Positive(message = "Тривалість виступу повинна бути додатним числом")
    private Integer durationMinutes;

    @NotNull(message = "Ідентифікатор сцени є обов'язковим")
    @Positive(message = "Ідентифікатор сцени повинен бути додатним числом")
    private Long stageId;

    @NotNull(message = "Ідентифікатор виконавця є обов'язковим")
    @Positive(message = "Ідентифікатор виконавця повинен бути додатним числом")
    private Long artistId;

    public PerformanceUpdateRequest() {
    }

    public PerformanceUpdateRequest(
            LocalDateTime performanceTime,
            Integer durationMinutes,
            Long stageId,
            Long artistId
    ) {
        this.performanceTime = performanceTime;
        this.durationMinutes = durationMinutes;
        this.stageId = stageId;
        this.artistId = artistId;
    }

    public LocalDateTime getPerformanceTime() {
        return performanceTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public Long getStageId() {
        return stageId;
    }

    public Long getArtistId() {
        return artistId;
    }

    public void setPerformanceTime(LocalDateTime performanceTime) {
        this.performanceTime = performanceTime;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public void setStageId(Long stageId) {
        this.stageId = stageId;
    }

    public void setArtistId(Long artistId) {
        this.artistId = artistId;
    }
}
