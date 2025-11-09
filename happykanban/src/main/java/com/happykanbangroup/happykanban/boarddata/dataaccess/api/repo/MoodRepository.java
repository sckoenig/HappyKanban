package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Mood;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Represents a repository for the management of {@link Mood} entities in a database.
 */

public interface MoodRepository extends JpaRepository<Mood, Long> {
    Optional<Mood> findByDateEqualsAndBoard_IdEquals(LocalDate date, Long id);
    List<Mood> findByDateBetweenAndBoard_IdEqualsOrderByDate(LocalDate dateStart, LocalDate dateEnd, Long id);
}
