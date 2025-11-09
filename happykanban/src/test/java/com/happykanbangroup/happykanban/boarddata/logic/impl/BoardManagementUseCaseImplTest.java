package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

public class BoardManagementUseCaseImplTest extends BaseTest {
    @Autowired
    private BoardManagementUseCase boardManagementUseCase;
    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private BoardAccessRepository boardAccessRepository;
    @Autowired
    private AccountRepository accountRepository;


    private Account savedUser;
    /**
     * A board {@link #savedUser} has access to
     */
    private Board savedBoard1;
    /**
     * A board {@link #savedUser} does not have access to
     */
    private Board otherBoard;

    @BeforeEach
    public void setUpAll() {
        savedBoard1 = boardRepository.save(new Board("board1"));
        otherBoard = boardRepository.save(new Board("otherBoard"));
        Account user = new Account("hui@gmail.com", "surname", "name", "password", "picture");
        savedUser = accountRepository.save(user);
        boardAccessRepository.save(new BoardAccess(user, savedBoard1, Role.ADMIN, null));
    }

    @AfterEach
    public void tearDownAll() {
        boardAccessRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void createBoard() {
        Board board2 = boardManagementUseCase.createBoard("board2", savedUser.getId());
        Board loadedBoard2 = boardRepository.findById(board2.getId()).orElseThrow(NoSuchElementException::new);
        List<BoardAccess> access = boardAccessRepository.findByBoard_Id(board2.getId());
        Assertions.assertEquals(board2, loadedBoard2);
        Assertions.assertEquals( 1, access.size());
        Assertions.assertEquals( savedUser.getId(), access.get(0).getUser().getId());
    }

    @Test
    void shouldThrowExceptionUpdateNonExistedBoard() {
        Board notSavedBoard = new Board();
        notSavedBoard.setId(100L);
        assertThrows(BoardNotFoundException.class, () -> boardManagementUseCase.updateBoard(notSavedBoard));
    }

    @Test
    void shouldUpdateExistedBoard() throws BoardNotFoundException {
        savedBoard1.setTitle("updatedTitel");
        Board storedBoard = boardManagementUseCase.updateBoard(savedBoard1);
        assertEquals(savedBoard1.getTitle(), storedBoard.getTitle());
    }

    @Test
    void shouldGetBoardsForUser() {
        List<Board> boards = boardManagementUseCase.getBoardsForUser(savedUser.getId());
        assertEquals(boards.size(), 1);
        assertEquals(boards.get(0).getId(), savedBoard1.getId());
    }

    @Test
    void shouldThrowExceptionDeleteNotExistedBoard() {
        assertThrows(BoardNotFoundException.class, () -> boardManagementUseCase.deleteBoard(100L));
    }

    @Test
    void shouldDeleteExistedBoard() throws BoardNotFoundException {
        boardAccessRepository.deleteByBoard_Id(savedBoard1.getId());
        boardManagementUseCase.deleteBoard(savedBoard1.getId());
        assertThat(boardRepository.findById(savedBoard1.getId())).isEmpty();
    }

    @Test
    void DeletionOfNotExistingBoardShouldThrow() {
        assertThrows(BoardNotFoundException.class,
                () -> boardManagementUseCase.deleteBoard(savedBoard1.getId()+ otherBoard.getId()));
        assertThat(boardRepository.findById(savedBoard1.getId())).isPresent();
    }
}
