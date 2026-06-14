package ua.opnu.labwork2.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Festival;
import ua.opnu.labwork2.model.Visitor;
import ua.opnu.labwork2.repository.VisitorRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class VisitorService {

    private final VisitorRepository visitorRepository;

    @Autowired
    public VisitorService(VisitorRepository visitorRepository){
        this.visitorRepository = visitorRepository;
    }

    public Visitor postNewVisitor(Visitor visitor){
        if (visitorRepository.existsByEmail(visitor.getEmail())) {
            throw new DuplicateResourceException("Відвідувач з електронною поштою " + visitor.getEmail() + " вже існує");
        }

        try {
            return visitorRepository.save(visitor);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося створити відвідувача", exception);
        }
    }

    public List<Visitor> getListVisit(){
        return visitorRepository.findAll();
    }

    public Visitor getInfoVisitor(Long id){
        return visitorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Відвідувача з ідентифікатором " + id + " не знайдено"));
    }

    public Visitor updateInfoVisitor(Long id, Visitor visitorDel){
        Visitor visitor = getInfoVisitor(id);
        if (visitorRepository.existsByEmailAndIdNot(visitorDel.getEmail(), id)) {
            throw new DuplicateResourceException("Відвідувач з електронною поштою " + visitorDel.getEmail() + " вже існує");
        }

        visitor.setEmail(visitorDel.getEmail());
        visitor.setFirstName(visitorDel.getFirstName());
        visitor.setLastName(visitorDel.getLastName());

        try {
            return visitorRepository.save(visitor);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося оновити ідентифікатор відвідувача " + id, exception);
        }
    }

    public void deleteVisitor(Long id){
        Visitor visitor = getInfoVisitor(id);
        boolean hasActiveFestivals = visitor.getFestivals() != null
                && visitor.getFestivals().stream()
                .anyMatch(festival -> festival.getEndDate() == null || !festival.getEndDate().isBefore(LocalDate.now()));

        if (hasActiveFestivals) {
            throw new ConflictOperationException("Відвідувача з ідентифікатором " + id + " не можна видалити, оскільки воно пов'язане з активними фестивалями");
        }

        try {
            visitorRepository.deleteById(id);
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Не вдалося видалити відвідувача з ідентифікатором " + id, exception);
        }
    }

    public List<Festival> getVisitorFest(Long id){
        return getInfoVisitor(id).getFestivals();
    }
}


//Зареєструвати нового відвідувача
//Отримати список відвідувачів
//Отримати інформацію про відвідувача
//Оновити дані відвідувача
//Видалити відвідувача
//Отримати фестивалі відвідувача
