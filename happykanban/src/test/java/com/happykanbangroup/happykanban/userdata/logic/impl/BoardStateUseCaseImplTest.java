package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardState;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardStateRepository;
import com.happykanbangroup.happykanban.userdata.dto.BoardStateDTO;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardStateUseCase;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;

import javax.security.auth.login.AccountNotFoundException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.VIEWER;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection.ASCENDING;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection.DESCENDING;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType.CREATED;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType.UPDATED;

class BoardStateUseCaseImplTest extends BaseTest {

    @Autowired
    private BoardStateUseCase boardStateUseCase;
    @Autowired
    private BoardAccessRepository boardAccessRepository;

    @Autowired
    private BoardStateRepository boardStateRepository;

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private AccountRepository accountRepository;

    private Account account1;
    private BoardAccess access1;
    private BoardAccess access2;
    private Board board1;

    private Account account2;
    private Account account3;
    private Board board2;

    private BoardStateDTO updatedBoardStateDTO;

    @BeforeEach
    void setUp() {
        account1 = accountRepository.save(new Account("account1@example.com", "Surname",
                "Name", "password", "picture"));
        board1 = boardRepository.save(new Board("own"));
        account2 = accountRepository.save(new Account("account2@example.com", "Surname",
                "Name", "password", "picture"));
        account3 = accountRepository.save(new Account("account3@example.com", "Surname",
                "Name", "password", "picture"));
        board2 = boardRepository.save(new Board("own"));
        access1 = boardAccessRepository.save(new BoardAccess(account1, board1, ADMIN, null));
        access2 = boardAccessRepository.save(new BoardAccess(account3, board1, VIEWER, null));
        BoardState boardState1 = new BoardState(access1, Collections.emptySet(), Collections.emptySet(), "BoardState1Filter",
                false, SortingType.CREATED, SortingDirection.ASCENDING, Collections.emptySet());
        Set<Long> assigned = new HashSet<>();
        assigned.add(account1.getId());
        assigned.add(null);
        updatedBoardStateDTO = new BoardStateDTO(Collections.emptySet(), assigned,
                "UpdateFilter", SortingType.PRIORITY, DESCENDING, Collections.emptySet());
        boardStateRepository.save(boardState1);
    }

    @AfterEach
    void tearDown() {
        boardStateRepository.deleteAll();
        boardAccessRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void findThrowExceptionIfNoBoardAccess() {
        Assertions.assertThrows(AccessDeniedException.class,
                () -> boardStateUseCase.findBoardState(board1.getId(), account2.getId()));
    }

    @Test
    void returnDefaultFilterIfBoardStateIsEmpty() {
        BoardStateDTO result = boardStateUseCase.findBoardState(board1.getId(), account3.getId());
        Assertions.assertEquals("", result.getTitleFilter());
        Assertions.assertEquals(UPDATED, result.getSortingType());
        Assertions.assertEquals(DESCENDING, result.getSortingDirection());
    }

    @Test
    void returnRightFilterIfBoardStateIsNotEmpty() {
        BoardStateDTO result = boardStateUseCase.findBoardState(board1.getId(), account1.getId());
        Assertions.assertEquals("BoardState1Filter", result.getTitleFilter());
        Assertions.assertEquals(CREATED, result.getSortingType());
        Assertions.assertEquals(ASCENDING, result.getSortingDirection());
    }

    @Test
    void shouldUpdateThrowExceptionIfBoardAccessIsEmpty() {
        Assertions.assertThrows(AccessDeniedException.class,
                () -> boardStateUseCase.updateBoardState(updatedBoardStateDTO, board1.getId(), account2.getId()));
    }
    @Test
    void shouldUpdate() throws ColumnNotFoundException, AccountNotFoundException, LabelNotFoundException {
        BoardState result = boardStateUseCase.updateBoardState(updatedBoardStateDTO, board1.getId(), account3.getId());
        Assertions.assertEquals("UpdateFilter", result.getTitleFilter());
        Assertions.assertEquals(SortingType.PRIORITY, result.getSortingType());
        Assertions.assertEquals(DESCENDING, result.getSortingDirection());
        Assertions.assertTrue(result.isUnassignedFilterIsSet());
        Assertions.assertEquals(1, result.getAssigneeFilter().size());
    }

}
