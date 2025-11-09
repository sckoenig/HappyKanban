package com.happykanbangroup.happykanban.boarddata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;

import java.util.List;

public interface BoardManagementUseCase {
    /**
     * This method creates a Board with title
     * Grants access to the given creator
     *
     * @param title   the title/name of the board
     * @param creator the initial user who should have access to the board
     * @return a new Board
     */
    Board createBoard(String title, Long creator);

    /**
     * Updates the Board with the given id.
     *
     * @param board the updated board
     * @return the updated Board
     */
    Board updateBoard(Board board) throws BoardNotFoundException;

    /**
     * Deletes the {@link Board} with the given id.
     *
     * @param id the id of the board to delete
     */
    void deleteBoard(Long id) throws BoardNotFoundException;

    /**
     * Find all boards for a User
     *
     * @param id the id of the user
     * @return a list of boards
     */
    List<Board> getBoardsForUser(Long id);

    /**
     * Finds a board by its id.
     *
     * @param id the Board's id.
     * @return the Board
     * @throws BoardNotFoundException if Board doesn't exit
     */
    Board getBoardByBoardId(Long id) throws BoardNotFoundException;
}
