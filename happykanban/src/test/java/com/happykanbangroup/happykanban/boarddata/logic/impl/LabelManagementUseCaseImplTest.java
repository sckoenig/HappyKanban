package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.*;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.LabelRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.LabelManagementUseCase;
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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class LabelManagementUseCaseImplTest extends BaseTest {

    @Autowired
    BoardRepository boardRepository;
    @Autowired
    ColumnRepository columnRepository;
    @Autowired
    CardRepository cardRepository;
    @Autowired
    LabelRepository labelRepository;

    @Autowired
    LabelManagementUseCase labelManagementUseCase;

    Board board;
    Column column;
    Card card1;
    Card card2;
    Label label1;
    Label label2;
    Label label3;

    LocalDateTime fixedDate;


    @BeforeEach
    void setUp() throws MalformedColorException {

        fixedDate = LocalDateTime.of(2015, 10, 10, 10, 12);

        board = boardRepository.save(new Board("SomeBoard"));
        column = columnRepository.save(new Column("SomeColumn", 0, board));

        label1 = labelRepository.save(new Label("Label1", new Color("#303030"), board));
        label2 = labelRepository.save(new Label("Label2", new Color("#405060"), board));
        label3 = labelRepository.save(new Label("Label3", new Color("#808080"), board));

        card1 = cardRepository.save(new Card("card1", "description_card1", fixedDate, fixedDate, 0, 0,
                null, column, new HashSet<>(List.of(label1, label3))));
        card2 = cardRepository.save(new Card("card2", "description_card2", fixedDate, fixedDate, 0, 0,
                null, column, new HashSet<>(List.of(label2, label3))));
    }

    @AfterEach
    void tearDown() {
        cardRepository.deleteAll();
        labelRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();
    }

    @Test
    void createLabel_Success() throws MalformedColorException, BoardNotFoundException {
        Long boardId = board.getId();

        Label newLabel = labelManagementUseCase.createLabel("NewLabel", "#000000", boardId);
        List<Label> boardLabels = labelRepository.findLabelsByBoardId(boardId);

        assertThat(boardLabels).hasSize(4);
        assertThat(boardLabels).containsExactlyInAnyOrder(label1, label2, label3, newLabel);
    }

    @Test
    void updateLabel_Success() throws MalformedColorException, LabelNotFoundException {
        String newColor = "#111111";

        labelManagementUseCase.updateLabel(label1.getId(), label1.getName(), newColor);

        Optional<Label> loadedLabel = labelRepository.findById(label1.getId());
        assertThat(loadedLabel).isPresent();
        assertThat(loadedLabel.get().getName()).isEqualTo(label1.getName());
        assertThat(loadedLabel.get().getColor().getHexCode()).isEqualTo(newColor);
    }

    @Test
    void deleteLabel_Success() throws LabelNotFoundException {
        Long labelId = label3.getId();

        labelManagementUseCase.deleteLabel(labelId);
        Optional<Label> loadedLabel = labelRepository.findById(label3.getId());
        assertThat(loadedLabel).isEmpty();

        Optional<Card> loadedCard1 = cardRepository.findById(card1.getId());
        assertThat(loadedCard1).isPresent();
        assertThat(loadedCard1.get().getAssignedLabels()).containsExactly(label1);

        Optional<Card> loadedCard2 = cardRepository.findById(card2.getId());
        assertThat(loadedCard2).isPresent();
        assertThat(loadedCard2.get().getAssignedLabels()).containsExactly(label2);
    }

    @Test
    void deleteLabelsForBoard_Success() throws BoardNotFoundException {
        Long boardId = board.getId();

        cardRepository.deleteAllCardsByBoardId(boardId);
        labelManagementUseCase.deleteLabelsForBoard(boardId);

        List<Label> labelsForBoard = labelManagementUseCase.getLabelsForBoard(boardId);
        assertThat(labelsForBoard).isEmpty();

        List<Card> loadedCards = cardRepository.findAll();
        assertThat(loadedCards).isEmpty();

    }


}
