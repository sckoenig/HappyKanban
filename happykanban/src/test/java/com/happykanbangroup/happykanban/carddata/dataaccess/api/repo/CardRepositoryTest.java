package com.happykanbangroup.happykanban.carddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CardRepositoryTest extends BaseTest {

    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private ColumnRepository columnRepository;
    @Autowired
    private BoardRepository boardRepository;

    private Card card1;
    private Card card2;

    private Card card3;

    private Board board1;
    private Board board2;
    private Board board3;

    private Column column1Board1;
    private Column column2Board1;
    private Column column1Board2;


    @BeforeEach
    public void setUp() {

        board1 = new Board("board1");
        boardRepository.save(board1);

        board2 = new Board("board2");
        boardRepository.save(board2);

        board3 = new Board("board3");
        boardRepository.save(board3);

        column1Board1 = new Column("column1Board1", 1, board1);
        columnRepository.save(column1Board1);
        column2Board1 = new Column("column2Board1", 2, board1);
        columnRepository.save(column2Board1);
        column1Board2 = new Column("column2Board1", 1, board2);
        columnRepository.save(column1Board2);

        card1 = new Card("card1", "description_card1",
                LocalDateTime.of(2000, 1, 1, 1, 1),
                LocalDateTime.of(2000, 1, 2, 1, 1), 0, 0, null,
                column1Board1, new HashSet<>());
        cardRepository.save(card1);

        card2 = new Card("card2", "description_card2",
                LocalDateTime.of(2000, 1, 2,1, 1),
                LocalDateTime.of(2000, 1, 3, 1, 1), 0, 0, null,
                column1Board1, new HashSet<>());
        cardRepository.save(card2);

        card3 = new Card("card3", "description_card3",
                LocalDateTime.of(2000, 1, 2,1, 1),
                LocalDateTime.of(2000, 1, 3, 1, 1), 0, 0, null,
                column1Board2, new HashSet<>());
        cardRepository.save(card3);

    }

    @Test
    public void findCardByColumnId_Success(){
        Long columnId = column1Board1.getId();
        List<Card> loadedCards = cardRepository.findCardsByColumnId(columnId);

        assertEquals(2, loadedCards.size());
        assertTrue(loadedCards.contains(card1));
        assertTrue(loadedCards.contains(card2));

    }

    @Test
    public void findCardByColumnId_Success_Empty(){
        cardRepository.delete(card3);
        Long columnId = column1Board2.getId();
        List<Card> loadedCards = cardRepository.findCardsByColumnId(columnId);

        assertTrue(loadedCards.isEmpty());
    }

    @Test
    public void deleteAllCardsForBoard(){
        Long boardId = board1.getId();

        cardRepository.deleteAllCardsByBoardId(boardId);
        List<Card> loadedCards = cardRepository.findAll();
        assertThat(loadedCards).hasSize(1);
        assertThat(loadedCards).containsExactly(card3);

    }

    @AfterEach
    public void tearDown(){
        cardRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();

    }
}
