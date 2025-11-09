package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Represents a repository for the management of {@link Column} entities in a database.
 */

public interface ColumnRepository extends JpaRepository<Column, Long> {

    /**
     * Returns a List of {@link Column} entities belonging to a Board, ordered by the column's positions.
     *
     * @param boardId ID of the board
     * @return found columns
     */
    List<Column> findColumnsByBoardIdOrderByPosition(Long boardId);

}
