package com.happykanbangroup.happykanban.userdata.dataaccess.api.repo;


import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.ColumnRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.LabelRepository;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Color;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardState;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;


class BoardStateRepositoryTest extends BaseTest {

    @Autowired
    private BoardAccessRepository boardAccessRepository;
    @Autowired
    private BoardStateRepository boardStateRepository;
    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private LabelRepository labelRepository;
    @Autowired
    private ColumnRepository columnRepository;

    private Account user1;
    private Account user2;
    private Board board;

    private Label label1;
    private Label label2;

    private Column column1;
    private Column column2;
    private BoardAccess boardAccessUser1;
    private BoardAccess boardAccessUser2;

    private BoardState boardStateUser1;
    private BoardState boardStateUser2;

    @BeforeEach
    void setUp() throws MalformedColorException {
        user1 = accountRepository.save(new Account("user1@example.com", "Surname",
                "Name", "password", "picture"));
        user2 = accountRepository.save(new Account("user2@example.com", "Surname",
                "Name", "password", "picture"));

        board = boardRepository.save(new Board("someBoard"));
        column1 = columnRepository.save(new Column("Column1", 0, board));
        column2 = columnRepository.save(new Column("Column2", 1, board));
        label1 = labelRepository.save(new Label("Label1", new Color("#303030"), board));
        label2 = labelRepository.save(new Label("Label2", new Color("#808080"), board));

        boardAccessUser1 = boardAccessRepository.save(new BoardAccess(user1, board, Role.ADMIN, null));
        boardAccessUser2 = boardAccessRepository.save(new BoardAccess(user2, board, Role.ADMIN, null));

    }

    @Test
   // @Transactional //extends Session for lazily loaded collections (cannot load 3 Lists eagerly)
    void isSavedCorrectly() {

        Set<Label> filteredLabels = new HashSet<>(List.of(label1));
        Set<Account> filteredAccounts = new HashSet<>(List.of(user1));
        Set<Column> collapsedColumns = new HashSet<>(List.of(column1));

        boardStateUser1 = boardStateRepository.save(new BoardState(boardAccessUser1, filteredLabels,
                filteredAccounts, "Stringfilter", false, null, null, collapsedColumns));

        boardStateUser2 = boardStateRepository.save(new BoardState(boardAccessUser2, null,
                null, "Stringfilter", false, SortingType.PRIORITY, SortingDirection.ASCENDING, null));

        Optional<BoardState> loadedUser1 = boardStateRepository.findByBoardAccessId(boardAccessUser1.getId());
        Optional<BoardState> loadedUser2 = boardStateRepository.findByBoardAccessId(boardAccessUser2.getId());

        assertThat(loadedUser1).isPresent();
        assertThat(loadedUser1.get().getAssigneeFilter()).containsExactly(user1);
        assertThat(loadedUser1.get().getCollapsedColumns()).containsExactly(column1);
        assertThat(loadedUser1.get().getVisibleLabelsFilter()).containsExactly(label1);

        assertThat(loadedUser2).isPresent();
        assertThat(loadedUser2.get().getAssigneeFilter()).isEmpty();
        assertThat(loadedUser2.get().getSortingType()).isEqualTo(SortingType.PRIORITY);

    }

    @Test
    void cascadingDeleteBoardAccess(){

        boardAccessRepository.delete(boardAccessUser1);
        Optional<BoardState> shouldBeEmpty = boardStateRepository.findByBoardAccessId(boardAccessUser1.getId());
        Optional<BoardAccess> shouldAlsoBeEmpty = boardAccessRepository.findById(boardAccessUser1.getId());
        assertThat(shouldBeEmpty).isEmpty();
        assertThat(shouldAlsoBeEmpty).isEmpty();

    }

    @AfterEach
    void tearDown() {
        boardStateRepository.deleteAll();
        boardAccessRepository.deleteAll();
        labelRepository.deleteAll();
        columnRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

}
