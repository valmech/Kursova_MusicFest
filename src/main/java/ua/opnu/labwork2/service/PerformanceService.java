package ua.opnu.labwork2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Artist;
import ua.opnu.labwork2.model.Festival;
import ua.opnu.labwork2.model.Performance;
import ua.opnu.labwork2.model.Stage;
import ua.opnu.labwork2.repository.ArtistRepository;
import ua.opnu.labwork2.repository.PerformanceRepository;
import ua.opnu.labwork2.repository.StageRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class PerformanceService {

    private final PerformanceRepository performanceRepository;
    private final StageRepository stageRepository;
    private final ArtistRepository artistRepository;

    @Autowired
    public PerformanceService(
            PerformanceRepository performanceRepository,
            StageRepository stageRepository,
            ArtistRepository artistRepository
    ){
        this.performanceRepository = performanceRepository;
        this.stageRepository = stageRepository;
        this.artistRepository = artistRepository;
    }

    public Performance createPerf(Performance performance){
        Stage stage = getExistingStage(performance);
        Artist artist = getExistingArtist(performance);
        validatePerformanceBusinessRules(performance, stage, artist, null);
        performance.setStage(stage);
        performance.setArtist(artist);

        try {
            return performanceRepository.save(performance);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося створити виступ", exception);
        }
    }

    public List<Performance> getAllPerf(){
        return performanceRepository.findAll();
    }

    public Performance getInfoPerf(Long id){
        return performanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Виступ з ідентифікатором " + id + " не знайдено"));
    }

    public Performance updatePerf(Long id, Performance performanceDet){
        Performance performance = getInfoPerf(id);
        Stage stage = getExistingStage(performanceDet);
        Artist artist = getExistingArtist(performanceDet);
        validatePerformanceBusinessRules(performanceDet, stage, artist, id);

        performance.setDurationMinutes(performanceDet.getDurationMinutes());
        performance.setPerformanceTime(performanceDet.getPerformanceTime());
        performance.setStage(stage);
        performance.setArtist(artist);

        try {
            return performanceRepository.save(performance);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося оновити дані про продуктивність за допомогою ідентифікатора " + id, exception);
        }
    }

    public void deletePerf(Long id){
        Performance performance = getInfoPerf(id);
        if (performance.getPerformanceTime() != null && !performance.getPerformanceTime().isBefore(java.time.LocalDateTime.now())) {
            throw new ConflictOperationException("Активний або майбутній виступ з ідентифікатором " + id + " неможливо видалити");
        }
        try {
            performanceRepository.deleteById(id);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося видалити виступ з ідентифікатором " + id, exception);
        }
    }

    public Stage getPerfStage(Long id){
        return getInfoPerf(id).getStage();
    }

    private Stage getExistingStage(Performance performance) {
        if (performance.getStage() == null || performance.getStage().getId() == null) {
            throw new BadRequestException("Виконання має посилатися на існуючу сцену");
        }

        return stageRepository.findById(performance.getStage().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Сцена з ідентифікатором " + performance.getStage().getId() + " не знайдено"));
    }

    private Artist getExistingArtist(Performance performance) {
        if (performance.getArtist() == null || performance.getArtist().getId() == null) {
            throw new BadRequestException("Виступ має посилатися на існуючого виконавця");
        }

        return artistRepository.findById(performance.getArtist().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Артист з ідентифікатором " + performance.getArtist().getId() + " не знайдено"));
    }

    private void validatePerformanceBusinessRules(
            Performance performance,
            Stage stage,
            Artist artist,
            Long performanceId
    ) {
        if (performance.getDurationMinutes() == null || performance.getDurationMinutes() < 15 || performance.getDurationMinutes() > 480) {
            throw new BadRequestException("Тривалість виступу має бути між 15 і 480 хвилинами");
        }

        Festival festival = stage.getFestival();
        if (festival == null) {
            throw new ConflictOperationException("Виступ не може бути запланований на сцені без фестивалю");
        }

        LocalDate performanceDate = performance.getPerformanceTime().toLocalDate();
        if (festival.getStartDate() != null && performanceDate.isBefore(festival.getStartDate())) {
            throw new BadRequestException("Час виступу не може бути раніше дати початку фестивалю");
        }
        if (festival.getEndDate() != null && performanceDate.isAfter(festival.getEndDate())) {
            throw new BadRequestException("Час виступу не може бути пізніше дати закінчення фестивалю");
        }

        boolean duplicateExists = performanceId == null
                ? performanceRepository.existsByArtistIdAndStageIdAndPerformanceTime(
                        artist.getId(),
                        stage.getId(),
                        performance.getPerformanceTime()
                )
                : performanceRepository.existsByArtistIdAndStageIdAndPerformanceTimeAndIdNot(
                        artist.getId(),
                        stage.getId(),
                        performance.getPerformanceTime(),
                        performanceId
                );

        if (duplicateExists) {
            throw new DuplicateResourceException(
                    "Виступ для артиста " + artist.getId() + " на сцені " + stage.getId() + " на цей час вже існує"
            );
        }
    }
}

// Створити новий виступ
//Отримати список виступів
//Отримати інформацію про виступ
//Оновити виступ
//Видалити виступ
//Отримати виступи сцени
