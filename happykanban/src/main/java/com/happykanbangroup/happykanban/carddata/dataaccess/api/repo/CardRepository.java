package com.happykanbangroup.happykanban.carddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Represents a repository for the management of {@link Card} entities in a database.
 */

public interface CardRepository extends JpaRepository<Card, Long> {

    /**
     * Returns a List of {@link Card} entities belonging to a {@link Column}.
     *
     * @param columnId ID of the column
     * @return found cards
     */
    List<Card> findCardsByColumnId(Long columnId);

    /**
     * Returns a List of {@link Card} entities with the same assignee.
     *
     * @param assigneeId the card's assignee
     * @return found cards
     */
    List<Card> findCardsByAssigneeId(Long assigneeId);

    /**
     * Returns a List of {@link Card} entities, that have the given Label assigned to them.
     * @param id the label's id.
     * @return List of found cards.
     */
    List<Card> findCardsByAssignedLabelsId(Long id);

    /**
     * Deletes all Cards that belong to a board.
     * @param boardId the Board's ID
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM Card ca WHERE ca.column.id IN (SELECT co.id FROM Column co WHERE co.board.id=:boardId)")
    void deleteAllCardsByBoardId(Long boardId);
    //on Board Deletion: Delete Cards, then Labels.

}
