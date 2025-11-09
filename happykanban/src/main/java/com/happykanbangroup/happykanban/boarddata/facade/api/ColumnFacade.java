package com.happykanbangroup.happykanban.boarddata.facade.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnLockCouldNotBeAcquiredException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.IllegalPositionException;
import com.happykanbangroup.happykanban.boarddata.dto.ColumnDTO;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

public interface ColumnFacade {

    String ALL_COLUMNS_SUBSCRIPTION_TEMPLATE = "/topic/privateForBoard/%s/columns/all";

    /**
     * Creates a new Column from a {@link ColumnDTO}.
     *
     * @param column a ColumnDTO with details necessary for creating a new column
     * @param token  Token with authentication details
     * @throws BoardNotFoundException if board the column is created in doesn't exist
     */
    void createColumn(ColumnDTO column, UsernamePasswordAuthenticationToken token) throws BoardNotFoundException;

    /**
     * Updates the given Column
     *
     * @param column a ColumnDTO with details necessary for updating
     * @param token  Token with authentication details
     * @throws ColumnNotFoundException if column doesn't exist
     */
    void updateColumn(ColumnDTO column, UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException, BoardNotFoundException;

    /**
     * Deletes a column.
     *
     * @param column a ColumnDTO with details necessary for deletion
     * @param token  Token with authentication details
     * @throws ColumnNotFoundException if column doesn't exist
     * @throws BoardNotFoundException  if board doesn't exist
     * @throws ColumnLockCouldNotBeAcquiredException if locks for all Column Cards could not be acquired
     */
    void deleteColumn(ColumnDTO column, String sessionID, UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException, BoardNotFoundException, ColumnLockCouldNotBeAcquiredException;

    /**
     * Finds all Columns for a Board.
     *
     * @param boardId ID of the board to be deleted
     * @param token   Token with authentication details
     * @throws BoardNotFoundException if board doesn't exist
     */
    void getAllColumnsForBoard(Long boardId, UsernamePasswordAuthenticationToken token) throws BoardNotFoundException;


    /**
     * Moves a column to a different position
     *
     * @param column      a ColumnDTO with details necessary to move the column
     * @param newPosition the new index of the column
     * @param token       Token with authentication details
     * @throws IllegalPositionException if the new position is larger than the last columns
     *                                  position index of the current board
     * @throws ColumnNotFoundException  if column doesn't exist
     * @throws BoardNotFoundException   if board doesn't exist
     */
    void moveColumn(ColumnDTO column, int newPosition, UsernamePasswordAuthenticationToken token)
            throws BoardNotFoundException, ColumnNotFoundException, IllegalPositionException;
}

