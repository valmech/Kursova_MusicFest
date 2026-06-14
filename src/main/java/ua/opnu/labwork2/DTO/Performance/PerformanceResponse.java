package ua.opnu.labwork2.DTO.Performance;

import java.time.LocalDateTime;

public class PerformanceResponse {
    private Long id;
    private LocalDateTime performanceTime;
    private Integer durationMinutes;

    public PerformanceResponse() {
    }

    public PerformanceResponse(Long id, LocalDateTime performanceTime, Integer durationMinutes) {
        this.id = id;
        this.performanceTime = performanceTime;
        this.durationMinutes = durationMinutes;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getPerformanceTime() {
        return performanceTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPerformanceTime(LocalDateTime performanceTime) {
        this.performanceTime = performanceTime;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
