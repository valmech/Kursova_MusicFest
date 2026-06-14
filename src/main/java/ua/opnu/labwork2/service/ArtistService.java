package ua.opnu.labwork2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Artist;
import ua.opnu.labwork2.model.Performance;
import ua.opnu.labwork2.repository.ArtistRepository;
import ua.opnu.labwork2.repository.PerformanceRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final PerformanceRepository performanceRepository;

    @Autowired
    public ArtistService(ArtistRepository artistRepository, PerformanceRepository performanceRepository){
        this.artistRepository = artistRepository;
        this.performanceRepository = performanceRepository;
    }

    public Artist createArtist(Artist artist){
        try {
            return artistRepository.save(artist);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося створити виконавця", exception);
        }
    }

    public List<Artist> getAllArtist(){
        return artistRepository.findAll();
    }

    public Artist getInfoArtist(Long id){
        return artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Виконавця з ідентифікатором " + id + " не знайдено"));
    }

    public Artist updateArtist(Long id, Artist artistDetails) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Виконавця з ідентифікатором " + id + " не знайдено"));

        artist.setName(artistDetails.getName());
        artist.setGenre(artistDetails.getGenre());
        artist.setCountry(artistDetails.getCountry());

        try {
            return artistRepository.save(artist);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося оновити ідентифікатор виконавця " + id, exception);
        }
    }

    public void delArtist(Long id){
        Artist artist = getInfoArtist(id);
        boolean hasActivePerformances = artist.getPerformances() != null
                && artist.getPerformances().stream()
                .anyMatch(performance -> performance.getPerformanceTime() != null
                        && !performance.getPerformanceTime().isBefore(LocalDateTime.now()));

        if (hasActivePerformances) {
            throw new ConflictOperationException("Виконавця з ідентифікатором " + id + " не можна видалити, оскільки воно має активні виступи");
        }

        try {
            artistRepository.deleteById(id);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося видалити виконавця з ідентифікатором " + id, exception);
        }
    }

    public List<Performance> getFestArtist(Long id){
        getInfoArtist(id);
        return performanceRepository.findByArtistId(id);
    }
}

// Опис
//Створити нового виконавця
//Отримати список виконавців
//Отримати інформацію про виконавця
//Оновити дані виконавця
//Видалити виконавця
//Отримати виступи виконавця
