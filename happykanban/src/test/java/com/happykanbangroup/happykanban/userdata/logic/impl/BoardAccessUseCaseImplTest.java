package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardAccessNotfoundException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.VIEWER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class BoardAccessUseCaseImplTest extends BaseTest {

  @Autowired
  private BoardAccessRepository boardAccessRepository;

  @Autowired
  private BoardAccessUseCase boardAccessUseCase;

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

  @BeforeEach
  void setUp() {
    account1 = accountRepository.save(new Account("account1@example.com","Surname",
            "Name","password","picture"));
    board1 = boardRepository.save(new Board("own"));
    access1 = boardAccessRepository.save(new BoardAccess(account1, board1, ADMIN, null));

    account2 = accountRepository.save(new Account("account2@example.com","Surname",
            "Name","password","picture"));
    account3 = accountRepository.save(new Account("account3@example.com","Surname",
            "Name","password","picture"));
    board2 = boardRepository.save(new Board("own"));
    access2 = boardAccessRepository.save(new BoardAccess(account3, board1, VIEWER, null));
  }

  @AfterEach
  void tearDown() {
    boardAccessRepository.deleteAll();
    boardRepository.deleteAll();
    accountRepository.deleteAll();
  }


  @Transactional
  @Test
  void grantAccess_success() {
    BoardAccess access = boardAccessUseCase.grantAccess(board2, account2.getId(), ADMIN);

    assertThat(access.getUser()).isEqualTo(account2);
    assertThat(boardAccessRepository.findByBoard_Id(board2.getId())).hasSize(1);
  }

  @Test
  void getAccountsWhoHaveAccessToBoard() {
    List<Account> accounts = boardAccessUseCase.getAccountsWhoHaveAccessToBoard(board1.getId());

    assertThat(accounts).hasSize(2);
    assertThat(accounts.get(0)).isEqualTo(account1);
    assertThat(accounts.get(1)).isEqualTo(account3);
  }

  @Test
  void validateAccess_noThrowIfValid() {
    assertDoesNotThrow(()->boardAccessUseCase.validateAccess(account1.getId(), board1.getId()));
  }

  @Test
  void validateAccess_throwIfNoAccess() {
    assertThrows(AccessDeniedException.class,
            ()->boardAccessUseCase.validateAccess(account2.getId(), board1.getId()));
  }

  @Test
  void shouldThrowExceptionIfRequiredPriorityHigher(){
    assertThrows(AccessDeniedException.class,
            ()->boardAccessUseCase.validateAccess(account3.getId(), board1.getId(), ADMIN));
  }

  @Test
  void shouldThrowExceptionIfRequiredPriorityNotHigher(){
    assertDoesNotThrow(
            ()->boardAccessUseCase.validateAccess(account3.getId(), board1.getId(), VIEWER));
  }


  @Test
  void removeAllUserFromBoard() {
    BoardAccess otherAccess = boardAccessUseCase.grantAccess(board1, account2.getId(), ADMIN);
    int removes = boardAccessUseCase.removeAllUserFromBoard(board1.getId());

    assertThat(removes).isEqualTo(3);
    assertThat(boardAccessRepository.findById(access1.getId())).isNotPresent();
    assertThat(boardAccessRepository.findById(otherAccess.getId())).isNotPresent();
  }

  @Test
  void findBoardAccessWithBoardId() {
      assertThat(boardAccessUseCase.findBoardAccessWithBoardId(board1.getId())).hasSize(2);
  }

  @Test
  void updateRole() throws BoardAccessNotfoundException {
    long boardId = board1.getId();
    long accountId = account3.getId();

    boardAccessUseCase.updateRole(boardId, accountId, ADMIN);

    Optional<BoardAccess> access =  boardAccessRepository.findByUser_IdAndBoard_Id(accountId, boardId);
    assertTrue(access.isPresent());
    assertEquals(ADMIN, access.get().getRole());
  }

  @Test
  void removeUserFromBoard() throws BoardAccessNotfoundException {
    long boardId = board1.getId();
    long accountId = account3.getId();

    boardAccessUseCase.removeUserFromBoard(boardId, accountId);

    Optional<BoardAccess> access =  boardAccessRepository.findByUser_IdAndBoard_Id(accountId, boardId);
    assertTrue(access.isEmpty());
  }

}