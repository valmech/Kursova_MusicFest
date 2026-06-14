package ua.opnu.labwork2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Artist;
import ua.opnu.labwork2.model.Festival;
import ua.opnu.labwork2.repository.FestivalRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class FestivalService {

    private final FestivalRepository festivalRepository;

    @Autowired
    public FestivalService(FestivalRepository festivalRepository){
        this.festivalRepository = festivalRepository;
    }

    public Festival createNewFest(Festival festival){
        validateFestivalBusinessRules(festival);
        try {
            return festivalRepository.save(festival);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося створити фестиваль", exception);
        }
    }

    public List<Festival> getListFest(){
        return festivalRepository.findAll();
    }

    public Festival getInfoFest(Long id){
        return festivalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Фестиваль з ідентифікатором " + id + " не знайдено"));
    }

    public Festival putNewInfo(Long id, Festival festivalDet){
        Festival festival = getInfoFest(id);
        validateFestivalBusinessRules(festivalDet);
        festival.setName(festivalDet.getName());
        festival.setCity(festivalDet.getCity());
        festival.setStartDate(festivalDet.getStartDate());
        festival.setEndDate(festivalDet.getEndDate());

        try {
            return festivalRepository.save(festival);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося оновити фестиваль за допомогою ідентифікатора " + id, exception);
        }
    }

    public void deleteFest(Long id){
        Festival festival = getInfoFest(id);
        boolean isActiveFestival = festival.getEndDate() == null || !festival.getEndDate().isBefore(LocalDate.now());
        boolean hasActiveStages = festival.getStages() != null
                && festival.getStages().stream()
                .anyMatch(stage -> stage.getPerformances() != null
                        && stage.getPerformances().stream()
                        .anyMatch(performance -> performance.getPerformanceTime() != null
                                && !performance.getPerformanceTime().toLocalDate().isBefore(LocalDate.now())));

        if (isActiveFestival && hasActiveStages) {
            throw new ConflictOperationException("Фестиваль з ідентифікатором " + id + " неможливо видалити, оскільки з ним є активні пов'язані вистави");
        }

        try {
            festivalRepository.deleteById(id);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося видалити фестиваль з ідентифікатором " + id, exception);
        }
    }

    public List<Artist> getArtFest(Long id){
        return getInfoFest(id).getArtists();
    }

    private void validateFestivalBusinessRules(Festival festival) {
        if (festival.getStartDate() == null) {
            throw new BadRequestException("Потрібно вказати дату початку фестивалю");
        }
        if (festival.getEndDate() != null && festival.getEndDate().isBefore(festival.getStartDate())) {
            throw new BadRequestException("Дата закінчення фестивалю не може бути раніше дати початку");
        }
    }
}

//Створити новий фестиваль
//Отримати список фестивалів
//Отримати інформацію про фестиваль
//Оновити дані фестивалю
//Видалити фестиваль
//Отримати виконавців фестивалю
