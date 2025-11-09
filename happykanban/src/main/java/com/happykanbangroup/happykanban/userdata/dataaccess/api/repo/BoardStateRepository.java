package com.happykanbangroup.happykanban.userdata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Represents a repository for the management of {@link BoardState} entities in a database.
 */

public interface BoardStateRepository extends JpaRepository<BoardState, Long> {

    /**
     * Returns the {@link BoardState} entity with given boardaccess ID.
     *
     * @param boardAccessId ID of the boardAccess
     * @return all found BoardAccess
     */
    Optional<BoardState> findByBoardAccessId(Long boardAccessId);

}
