package ua.opnu.labwork2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.opnu.labwork2.model.Festival;

import java.util.List;

public interface FestivalRepository extends JpaRepository<Festival, Long> {
}
