package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Represents a repository for the management of {@link Label} entities in a database.
 */
public interface LabelRepository extends JpaRepository<Label, Long> {

    /**
     * Returns a List of {@link Label} entities belonging to a Board.
     *
     * @param boardId ID of the board
     * @return found labels
     */
    List<Label> findLabelsByBoardId(Long boardId);

    /**
     * Deletes all {@link Label} entities belonging to a board.
     * @param boardId ID of the board
     */
    @Modifying
    @Transactional
    void deleteAllLabelsByBoardId(Long boardId);

    /**
     * Returns a List of {@link Label} entities from a List of IDs.
     * @param labelIds IDs of the Labels to be found
     * @return Set of found labels
     */
    @Query("select l from Label l where l.id in :labelIds")
    Set<Label> findLabelsByLabelIds(@Param("labelIds") Set<Long> labelIds);


}

