package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnLockCouldNotBeAcquiredException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.IllegalPositionException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import com.happykanbangroup.happykanban.carddata.logic.api.LockUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Optional;

@Service
public class ColumnManagementUseCaseImpl implements ColumnManagementUseCase {

    private final BoardManagementUseCase boardManagementUseCase;
    private final ColumnRepository columnRepository;
    private final LockUseCase lockUseCase;

    @Autowired
    public ColumnManagementUseCaseImpl(@Lazy BoardManagementUseCase boardManagementUseCase, ColumnRepository columnRepository, LockUseCase lockUseCase) {
        this.boardManagementUseCase = boardManagementUseCase;
        this.columnRepository = columnRepository;
        this.lockUseCase = lockUseCase;
    }

    @Override
    public Column createColumn(String title, Long boardID) throws BoardNotFoundException {
        Assert.notNull(title, "Title can't be null");
        Assert.hasText(title, "Title can't be empty");

        int position = identifyPosition(boardID);
        Board board = boardManagementUseCase.getBoardByBoardId(boardID);

        return columnRepository.save(new Column(title, position, board));
    }

    /**
     * finds appropriate position for new column. If there are no columns yet, position is 0, else lastposition+1
     *
     * @return the position to use for a new column
     */
    private int identifyPosition(Long boardId) {

        List<Column> allColumns = findColumnsForBoard(boardId);
        return allColumns.size();
    }

    @Override
    public Column updateColumn(Long columnId, String title) throws ColumnNotFoundException {
        Assert.notNull(title, "Title can't be null");
        Assert.hasText(title, "Title can't be empty");
        Column column = columnRepository.findById(columnId).orElseThrow(ColumnNotFoundException::new);
        column.setTitle(title);
        return columnRepository.save(column);
    }

    @Override
    public void deleteColumn(Long columnID, String lockId) throws ColumnNotFoundException, ColumnLockCouldNotBeAcquiredException {
        Column columnToDelete = columnRepository.findById(columnID).orElseThrow(ColumnNotFoundException::new);

        try {
            lockUseCase.acquireLockForAllCardsInColumn(lockId, columnID);
        } catch (RuntimeException | CardNotFoundException e) { //failed Transactions throw RuntimeException
            throw new ColumnLockCouldNotBeAcquiredException("One or more cards are currently locked by another user.");
        }

        int columnPosition = columnToDelete.getPosition();
        Long boardID = columnToDelete.getBoard().getId();

        columnRepository.delete(columnToDelete);
        updateColumnPositionsOnDelete(columnPosition, boardID);
    }

    // adjusts other column's position if a column is deleted.
    private void updateColumnPositionsOnDelete(int deletedIndex, Long boardId) {
        List<Column> allColumns = findColumnsForBoard(boardId);

        for (int i = deletedIndex; i < allColumns.size(); i++) {
            allColumns.get(i).setPosition(i);
            columnRepository.save(allColumns.get(i));
        }
    }

    @Override
    public List<Column> findColumnsForBoard(Long boardID) {
        return columnRepository.findColumnsByBoardIdOrderByPosition(boardID);
    }

    @Override
    @Transactional
    public List<Column> changePositionOfColumn(long columnID, long boardID, int newPosition)
            throws ColumnNotFoundException, IllegalPositionException {
        List<Column> columns = findColumnsForBoard(boardID);
        Optional<Column> columnOptional = columns.stream().filter(it -> it.getId().equals(columnID)).findFirst();
        if (columnOptional.isEmpty()) {
            throw new ColumnNotFoundException();
        }
        if (newPosition > columns.size() - 1 || newPosition < 0) {
            throw new IllegalPositionException();
        }
        Column column = columnOptional.get();
        int oldPosition = column.getPosition();
        if (newPosition > oldPosition) {
            for (Column current : columns) {
                if (current.getPosition() > oldPosition &&
                        current.getPosition() <= newPosition) {
                    current.setPosition(current.getPosition() - 1);
                    columnRepository.save(current);
                }
            }
        } else {
            for (Column current : columns) {
                if (current.getPosition() < oldPosition &&
                        current.getPosition() >= newPosition) {
                    current.setPosition(current.getPosition() + 1);
                    columnRepository.save(current);
                }
            }
        }
        column.setPosition(newPosition);
        columnRepository.save(column);
        return columns;
    }

    @Override
    public Column getColumnById(Long columnId) throws ColumnNotFoundException {
        return columnRepository.findById(columnId).orElseThrow(ColumnNotFoundException::new);
    }

    @Override
    public Long getBoardIdForColumnId(Long columnId) throws ColumnNotFoundException {
        Column column = columnRepository.findById(columnId).orElseThrow(ColumnNotFoundException::new);
        return column.getBoard().getId();
    }

}
