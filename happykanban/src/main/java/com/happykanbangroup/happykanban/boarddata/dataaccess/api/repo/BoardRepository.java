package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Represents a repository for the management of {@link Board} entities in a database.
 */

public interface BoardRepository extends JpaRepository<Board, Long> {

    /**
     * Returns all {@link Board} entities a User has access to.
     *
     * @param userID ID of the User
     * @return all found Boards
     */
    @Query(
            value = "select * from board join board_access on board.id=board_access.board_id where board_access.user_id=:user_id",
            nativeQuery = true)
    List<Board> findBoardsByUserId(@Param("user_id") Long userID);

}