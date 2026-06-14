package ua.opnu.labwork2.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;

@Entity
@Table(name="performance")
public class Performance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime performanceTime;
    private Integer durationMinutes;

    @ManyToOne
    @JoinColumn(name = "stage_id")
    @JsonIgnoreProperties("performances")
    private Stage stage;

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }


    @ManyToOne
    @JoinColumn(name = "artist_id")
    @JsonIgnoreProperties({"performances", "artist"})
    private Artist artist;

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    public Performance() {
    }

    public Performance(Long id, LocalDateTime performanceTime, Integer durationMinutes) {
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
