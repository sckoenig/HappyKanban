package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnLockCouldNotBeAcquiredException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.IllegalPositionException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.carddata.common.api.exception.CardNotFoundException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

public class ColumnManagementUseCaseImplTest extends BaseTest {

    @Autowired
    BoardRepository boardRepository;
    @Autowired
    ColumnRepository columnRepository;

    // is tested
    @Autowired
    ColumnManagementUseCase columnManagementUseCase;

    Board board1;
    Board board2;
    Board emptyBoard;

    Column column1Board1;
    Column column2Board1;
    Column column1Board2;

    @BeforeEach
    void setUp() {
        board1 = new Board("board1");
        board2 = new Board("board2");
        emptyBoard = new Board("empty Board");
        boardRepository.save(board1);
        boardRepository.save(board2);
        boardRepository.save(emptyBoard);

        column1Board1 = new Column("column1, board1", 0, board1);
        column2Board1 = new Column("column2, board1", 1, board1);
        column1Board2 = new Column("column1, board2", 0, board2);
        columnRepository.save(column1Board1);
        columnRepository.save(column2Board1);
        columnRepository.save(column1Board2);
    }

    @AfterEach
    void tearDownAll() {
        columnRepository.deleteAll();
        boardRepository.deleteAll();
    }

    @Test
    void createColumn_Success() throws BoardNotFoundException {
        Column newColumn = columnManagementUseCase.createColumn("newColumn", board1.getId());
        List<Column> allColumns = columnRepository.findColumnsByBoardIdOrderByPosition(board1.getId());

        assertThat(allColumns).containsExactly(column1Board1, column2Board1, newColumn);
        assertThat(newColumn.getPosition()).isEqualTo(2);
    }

    @Test
    void createColumn_emptyBoard_Success() throws BoardNotFoundException {
        Column newColumn = columnManagementUseCase.createColumn("newColumn", emptyBoard.getId());
        List<Column> allColumns = columnRepository.findColumnsByBoardIdOrderByPosition(emptyBoard.getId());

        assertThat(allColumns).containsExactly(newColumn);
        assertThat(newColumn.getPosition()).isEqualTo(0);
    }


    @Test
    void createColumn_unknownBoard_Fail() {
        assertThatExceptionOfType(BoardNotFoundException.class).isThrownBy(() -> columnManagementUseCase.createColumn("newColumn", 999999L));
    }

    @Test
    void updateColumn_Success() throws ColumnNotFoundException {
        column1Board2.setTitle("newTitle");
        Column loadedColumn = columnManagementUseCase.updateColumn(column1Board2.getId(), column1Board2.getTitle());

        assertThat(loadedColumn).isEqualTo(column1Board2);
    }

    @Test
    void updateColumn_unknownColumn_Fail() {
        Column unknownColumn = new Column("Random", 10, board1);
        unknownColumn.setId(99999L);
        assertThatExceptionOfType(ColumnNotFoundException.class).isThrownBy(() -> columnManagementUseCase.updateColumn(unknownColumn.getId(), unknownColumn.getTitle()));
    }

    @Test
    void deleteColumn_Success() throws ColumnNotFoundException, BoardNotFoundException, ColumnLockCouldNotBeAcquiredException, CardNotFoundException {
        Column column3Board2 = new Column("column3Board2", 2, board2);
        Column column4Board2 = new Column("column4Board2", 3, board2);
        Column willBeDeleted = new Column("column2Board2", 1, board2);
        columnRepository.save(willBeDeleted);
        columnRepository.save(column3Board2);
        columnRepository.save(column4Board2);

        columnManagementUseCase.deleteColumn(willBeDeleted.getId(), "abc");

        List<Column> loadedColumns = columnManagementUseCase.findColumnsForBoard(board2.getId());
        assertThat(loadedColumns).containsExactly(column1Board2, column3Board2, column4Board2);
        for (int i = 0; i < loadedColumns.size(); i++) {
            assertThat(loadedColumns.get(i).getPosition()).isEqualTo(i);
        }
    }

    @Test
    void deleteColumn_unknownColumn_Fail() {
        assertThatExceptionOfType(ColumnNotFoundException.class).isThrownBy(() -> columnManagementUseCase.deleteColumn(99999L, "abc"));
    }

    @Test
    void changePositionOfColumn_success_toLeft() throws ColumnNotFoundException, IllegalPositionException, BoardNotFoundException {
        Column column3Board1 = new Column("column3, Board1", 2, board1);
        columnRepository.save(column3Board1);

        List<Column> returnedColumns = columnManagementUseCase.changePositionOfColumn(column2Board1.getId(), board1.getId(), 2);
        List<Column> loadedColumns = columnManagementUseCase.findColumnsForBoard(board1.getId());

        for (Column column : returnedColumns) {
            Optional<Column> columnOptional = loadedColumns.stream()
                    .filter(it -> it.getId().equals(column.getId())).findFirst();
            assertThat(columnOptional).isPresent();
            assertThat(columnOptional.get().getPosition()).isEqualTo(column.getPosition());
            switch (column.getTitle()) {
                case "column1, board1" -> assertThat(column.getPosition()).isEqualTo(0);
                case "column2, board1" -> assertThat(column.getPosition()).isEqualTo(2);
                case "column3, Board1" -> assertThat(column.getPosition()).isEqualTo(1);
            }
        }
    }

    @Test
    void changePositionOfColumn_success_toRight() throws ColumnNotFoundException, IllegalPositionException, BoardNotFoundException {
        Column column3Board1 = new Column("column3, Board1", 2, board1);
        columnRepository.save(column3Board1);

        List<Column> returnedColumns = columnManagementUseCase
                .changePositionOfColumn(column2Board1.getId(), board1.getId(), 0);
        List<Column> loadedColumns = columnManagementUseCase.findColumnsForBoard(board1.getId());

        for (Column column : returnedColumns) {
            Optional<Column> columnOptional = loadedColumns.stream()
                    .filter(it -> it.getId().equals(column.getId())).findFirst();
            assertThat(columnOptional).isPresent();
            assertThat(columnOptional.get().getPosition()).isEqualTo(column.getPosition());
            switch (column.getTitle()) {
                case "column1, board1" -> assertThat(column.getPosition()).isEqualTo(1);
                case "column2, board1" -> assertThat(column.getPosition()).isEqualTo(0);
                case "column3, Board1" -> assertThat(column.getPosition()).isEqualTo(2);
            }
        }
    }

    @Test
    void changePositionOfColumn_unkowmColumn_fail() {
        assertThatExceptionOfType(ColumnNotFoundException.class)
                .isThrownBy(() -> columnManagementUseCase
                        .changePositionOfColumn(column1Board1.getId(), board2.getId(), 1));
    }

    @Test
    void changePositionOfColumn_illegalPosition_fail() {
        assertThatExceptionOfType(IllegalPositionException.class)
                .isThrownBy(() -> columnManagementUseCase
                        .changePositionOfColumn(column1Board1.getId(), board1.getId(), 2));
        assertThatExceptionOfType(IllegalPositionException.class)
                .isThrownBy(() -> columnManagementUseCase
                        .changePositionOfColumn(column1Board1.getId(), board1.getId(), -1));
    }

}
