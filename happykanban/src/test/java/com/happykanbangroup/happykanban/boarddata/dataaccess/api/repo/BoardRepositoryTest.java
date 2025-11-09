package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardRepositoryTest extends BaseTest {

    @Autowired
    private BoardRepository boardRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private BoardAccessRepository boardAccessRepository;

    private Account user1;
    private Account user2;
    private Account user3;

    private Board board1;
    private Board board2;
    private Board board3;

    private BoardAccess boardAccessUser1Board1;
    private BoardAccess boardAccessUser1Board2;
    private BoardAccess boardAccessUser2Board3;

    @BeforeAll
    public void setUpAll() {
        // The container is already started here
        user1 = new Account("user1@test.de", null, "user1", "password", "filepath");
        accountRepository.save(user1);
        user2 = new Account("user2@test.de", null, "user2", "password", "filepath");
        accountRepository.save(user2);
        user3 = new Account("user3@test.de", null, "user3", "password", "filepath");
        accountRepository.save(user3);

        board1 = new Board("board1");
        boardRepository.save(board1);
        board2 = new Board("board2");
        boardRepository.save(board2);
        board3 = new Board("board3");
        boardRepository.save(board3);

        boardAccessUser1Board1 = new BoardAccess(user1, board1, Role.ADMIN, null);
        boardAccessRepository.save(boardAccessUser1Board1);
        boardAccessUser1Board2 = new BoardAccess(user1, board2, Role.ADMIN, null);
        boardAccessRepository.save(boardAccessUser1Board2);
        boardAccessUser2Board3 = new BoardAccess(user2, board3, Role.ADMIN, null);
        boardAccessRepository.save(boardAccessUser2Board3);
    }

    @Test
    public void findBoardsByUserId_Success(){

        Long userId = user1.getId();
        List<Board> loadedBoards = boardRepository.findBoardsByUserId(userId);

        assertEquals(2, loadedBoards.size());
        assertTrue(loadedBoards.contains(board1));
        assertTrue(loadedBoards.contains(board2));
    }

    @Test
    public void findBoardsByUserId_Success_Empty(){
        Long userId = user3.getId();
        List<Board> loadedBoards = boardRepository.findBoardsByUserId(userId);

        assertTrue(loadedBoards.isEmpty());
    }

    @AfterAll
    public void tearDownAll(){
        boardAccessRepository.deleteAll();
        accountRepository.deleteAll();
        boardRepository.deleteAll();

    }

}
