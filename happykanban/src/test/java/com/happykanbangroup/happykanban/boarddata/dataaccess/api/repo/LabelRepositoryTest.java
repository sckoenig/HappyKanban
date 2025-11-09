package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;


import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Color;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

public class LabelRepositoryTest extends BaseTest {

    @Autowired
    private LabelRepository labelRepository;
    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private ColumnRepository columnRepository;

    private Board board;
    private Column column;

    private Card card;
    private Label label1;
    private Label label2;
    private Label label3;
    LocalDateTime fixedDate;

    @BeforeEach
    public void setUp() throws MalformedColorException {

        fixedDate = LocalDateTime.of(2015, 10, 10, 10, 12);

        board = new Board("board1");
        boardRepository.save(board);


        column = new Column("column", 0, board);
        columnRepository.save(column);

        label1 = labelRepository.save(new Label("Label1", new Color("#303030"), board));
        label2 = labelRepository.save(new Label("Label2", new Color("#405060"), board));
        label3 = labelRepository.save(new Label("Label3", new Color("#808080"), board));

        card = cardRepository.save(new Card("card1", "description_card1", fixedDate, fixedDate, 0, 0,
                null, column, new HashSet<>(List.of(label1, label3))));
    }

    @Test
    void isSavedCorrectly() {

        List<Label> foundLabels = labelRepository.findLabelsByBoardId(board.getId());
        assertThat(foundLabels).hasSize(3);
        assertThat(foundLabels).containsExactlyInAnyOrder(label1, label2, label3);

        Optional<Card> loadedCard = cardRepository.findById(card.getId());
        assertThat(loadedCard).isPresent();
        assertThat(loadedCard.get().getAssignedLabels()).containsExactlyInAnyOrder(label1, label3);

    }

    @Test
    void findLabelsByLabelIds(){

        Set<Long> labelIds = new HashSet<>(List.of(label1.getId(), label3.getId()));

        Set<Label> foundLabels = labelRepository.findLabelsByLabelIds(labelIds);

        assertThat(foundLabels).hasSize(2);
        assertThat(foundLabels).containsExactly(label1, label3);

    }

    @AfterEach
    void tearDown() {

        cardRepository.deleteAll();
        labelRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();

    }


}
