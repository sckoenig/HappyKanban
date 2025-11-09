package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class ColumnRepositoryTest extends BaseTest {

    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private ColumnRepository columnRepository;

    private Board board1;
    private Board board2;
    private Board board3;

    private Column column1Board1;
    private Column column2Board1;
    private Column column1Board2;

    @BeforeEach
    public void setUp(){

        board1 = new Board("board1");
        board1 = boardRepository.save(board1);

        board2 = new Board("board2");
        board2 = boardRepository.save(board2);

        board3 = new Board("board3");
        board3 = boardRepository.save(board3);

        column1Board1 = new Column("column1Board1", 1, board1);
        columnRepository.save(column1Board1);
        column2Board1 = new Column("column2Board1", 2, board1);
        columnRepository.save(column2Board1);
        column1Board2 = new Column("column2Board1", 1, board2);
        columnRepository.save(column1Board2);
    }

    @Test
    public void findColumnsByBoardIdOrderedByPosition_Success(){

        Long boardId = board1.getId();

        List<Column> loadedColumns = columnRepository.findColumnsByBoardIdOrderByPosition(boardId);

        assertEquals(2, loadedColumns.size());

        assertThat(loadedColumns).isSortedAccordingTo((Comparator.comparingInt(Column::getPosition)));
        assertThat(loadedColumns).containsExactly(column1Board1, column2Board1);
        assertThat(loadedColumns).doesNotContain(column1Board2);

    }

    @Test
    public void findColumnsByBoardIdOrderedByPosition_Success_Empty(){

        Long boardId = board3.getId();

        List<Column> loadedColumns = columnRepository.findColumnsByBoardIdOrderByPosition(boardId);

        assertTrue(loadedColumns.isEmpty());
    }

    @Test
    public void onDeleteCascade_Success(){

        Long boardId = board1.getId();

        List<Column> loadedColumns = columnRepository.findColumnsByBoardIdOrderByPosition(boardId);
        assertTrue(loadedColumns.contains(column1Board1));

        boardRepository.delete(board1);

        for (Column col : loadedColumns){
            Long colId = col.getId();
            Optional<Column> shouldBeDeleted = columnRepository.findById(colId);
            assertTrue(shouldBeDeleted.isEmpty());
        }

    }

    @AfterEach
    public void TearDown(){
        columnRepository.deleteAll();
        boardRepository.deleteAll();
    }

}
