package ua.opnu.labwork2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.opnu.labwork2.model.Performance;

import java.time.LocalDateTime;
import java.util.List;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
    List<Performance> findByArtistId(Long artistId);

    boolean existsByArtistIdAndStageIdAndPerformanceTime(Long artistId, Long stageId, LocalDateTime performanceTime);

    boolean existsByArtistIdAndStageIdAndPerformanceTimeAndIdNot(
            Long artistId,
            Long stageId,
            LocalDateTime performanceTime,
            Long id
    );
}
