package com.happykanbangroup.happykanban.boarddata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnLockCouldNotBeAcquiredException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.IllegalPositionException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;

import java.util.List;

public interface ColumnManagementUseCase {

    /**
     * Creates a new {@link Column} for a {@link Board} with the given title and calculates its position.
     *
     * @param title   Title for the new Column, must not be null or empty
     * @param boardID ID of the board for which the column is created, must not be null
     * @return a new Column
     */
    Column createColumn(String title, Long boardID) throws BoardNotFoundException;


    /**
     * Updates a column.
     *
     * @param columnID ID of the column to be updated
     * @param title    new title for the column
     * @return updated Column
     * @throws ColumnNotFoundException if Column doesn't exist.
     */
    Column updateColumn(Long columnID, String title) throws ColumnNotFoundException;

    /**
     * Deletes the chosen {@link Column}.
     *
     * @param columnID ID of the column that is deleted.
     * @param lockId   ID of the user to acquire column locks.
     * @throws ColumnNotFoundException if Column doesn't exist.
     */
    void deleteColumn(Long columnID, String lockId) throws ColumnNotFoundException, BoardNotFoundException, ColumnLockCouldNotBeAcquiredException;

    /**
     * Finds all {@link Column} Entities for a {@link Board}.
     *
     * @param boardID ID of the board
     * @return List of found columns
     * @throws BoardNotFoundException if Board doesn't exist
     */
    List<Column> findColumnsForBoard(Long boardID) throws BoardNotFoundException;

    /**
     * Changes the position all {@link Column} Entities for a {@link Board}.
     *
     * @param columnID    ID of the column
     * @param boardID     ID of the board
     * @param newPosition the new position of the Column
     * @return List of columns with changed {@link Column#getPosition()} values
     * @throws ColumnNotFoundException  if there is no column with given id in the board
     * @throws IllegalPositionException if the new position is larger than the last columns
     *                                  position index of the current board
     */
    List<Column> changePositionOfColumn(long columnID, long boardID, int newPosition) throws ColumnNotFoundException,
            IllegalPositionException;

    /**
     *
     * Finds a column via its technical ID.
     *
     * @param columnId ID of the column
     * @return the column
     * @throws ColumnNotFoundException if column with that ID doesn't exist
     */
    Column getColumnById(Long columnId) throws ColumnNotFoundException;


    /**
     * Returns the ID of the board the given column belongs to.
     *
     * @param columnId ID of the column
     * @return ID of the board
     * @throws ColumnNotFoundException if column doesn't exist
     */
    Long getBoardIdForColumnId(Long columnId) throws ColumnNotFoundException;

}
