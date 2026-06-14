package ua.opnu.labwork2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Festival;
import ua.opnu.labwork2.model.Stage;
import ua.opnu.labwork2.repository.FestivalRepository;
import ua.opnu.labwork2.repository.StageRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StageService {

    private final StageRepository stageRepository;
    private final FestivalRepository festivalRepository;

    @Autowired
    public StageService(StageRepository stageRepository, FestivalRepository festivalRepository){
        this.stageRepository = stageRepository;
        this.festivalRepository = festivalRepository;
    }

    public Stage createNewStage(Stage stage){
        validateStageBusinessRules(stage);
        stage.setFestival(getExistingFestival(stage.getFestival().getId()));

        try {
            return stageRepository.save(stage);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося створити сцену", exception);
        }
    }

    public List<Stage> getListStage(){
        return stageRepository.findAll();
    }

    public Stage getInfoStage(Long id){
        return stageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Сцена з ідентифікатором " + id + " не знайдена"));
    }

    public Stage updateStage(Long id, Stage stageDet){
        Stage stage = getInfoStage(id);
        validateStageBusinessRules(stageDet);
        stage.setName(stageDet.getName());
        stage.setCapacity(stageDet.getCapacity());
        stage.setFestival(getExistingFestival(stageDet.getFestival().getId()));

        try {
            return stageRepository.save(stage);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося оновити сцену з ідентифікатором " + id, exception);
        }
    }

    public void geleteStage(Long id){
        Stage stage = getInfoStage(id);
        boolean hasActivePerformances = stage.getPerformances() != null
                && stage.getPerformances().stream()
                .anyMatch(performance -> performance.getPerformanceTime() != null
                        && !performance.getPerformanceTime().isBefore(LocalDateTime.now()));

        if (hasActivePerformances) {
            throw new ConflictOperationException("Стадія з ідентифікатором " + id + " не можна видалити, оскільки воно має активні виступи");
        }

        try {
            stageRepository.deleteById(id);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося видалити етап з ідентифікатором " + id, exception);
        }
    }

    public Festival getFestStage(Long id) {
        return getInfoStage(id).getFestival();
    }

    private void validateStageBusinessRules(Stage stage) {
        if (stage.getFestival() == null || stage.getFestival().getId() == null) {
            throw new BadRequestException("Сцена повинна посилатися на існуючий фестиваль");
        }
        if (stage.getCapacity() == null || stage.getCapacity() < 50) {
            throw new BadRequestException("Місткість сцени повинна бути щонайменше 50 осіб");
        }
    }

    private Festival getExistingFestival(Long festivalId) {
        Festival festival = festivalRepository.findById(festivalId)
                .orElseThrow(() -> new ResourceNotFoundException("Фестиваль з ідентифікатором " + festivalId + " не знайдено"));

        if (festival.getEndDate() != null && festival.getEndDate().isBefore(LocalDate.now())) {
            throw new ConflictOperationException("Сцену не можна призначити до завершеного фестивалю");
        }

        return festival;
    }
}


//Створити нову сцену
//Отримати список сцен
//Отримати інформацію про сцену
//Оновити сцену
//Видалити сцену
//Отримати фестиваль сцени
