package com.happykanbangroup.happykanban.userdata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardAccessRepositoryTest extends BaseTest {

    @Autowired
    private BoardAccessRepository boardAccessRepository;

    @Autowired
    private BoardRepository boardRepository;

    @Autowired
    private AccountRepository accountRepository;

    private Account account1;
    private BoardAccess access1;
    private Board board1;

    private Account account2;
    private BoardAccess access2;
    private Board board2;

    @BeforeEach
    void setUp() {
        account1 = accountRepository.save(new Account("account1@example.com","Surname",
                "Name","password","picture"));
        board1 = boardRepository.save(new Board("own"));
        access1 = boardAccessRepository.save(new BoardAccess(account1, board1, Role.ADMIN, null));

        account2 = accountRepository.save(new Account("account2@example.com","Surname",
                "Name","password","picture"));
        board2 = boardRepository.save(new Board("own"));
        access2 = boardAccessRepository.save(new BoardAccess(account2, board2, Role.ADMIN, null));
    }

    @Test
    public void findByBoard_Id(){
        List<BoardAccess> accesses = boardAccessRepository.findByBoard_Id(board1.getId());
        assertThat(accesses).hasSize(1);
        assertThat(accesses.get(0).getUser()).isEqualTo(account1);
    }

    @Test
    public void existsByUser_IdAndBoard_Id_existing(){
        assertThat(boardAccessRepository.existsByUser_IdAndBoard_Id(account1.getId(),board1.getId())).isTrue();
    }

    @Test
    public void existsByUser_IdAndBoard_Id_absent(){
        assertThat(boardAccessRepository.existsByUser_IdAndBoard_Id(account1.getId(),board2.getId())).isFalse();
    }

    @Test
    public void findByUser_IdEqualsAndBoard_IdEquals_Id_absent(){
        Optional<BoardAccess> result = boardAccessRepository.findByUser_IdAndBoard_Id(account1.getId(),board2.getId());
        assertTrue(result.isEmpty());
    }

    @Test
    public void findByUser_IdEqualsAndBoard_IdEquals_Id_existing(){
        Optional<BoardAccess> result = boardAccessRepository.findByUser_IdAndBoard_Id(account1.getId(),board1.getId());
        assertTrue(result.isPresent());
    }

    @Test
    public void deleteByUser_IdAndBoard_Id_deleteOne(){
        int deletions = boardAccessRepository.deleteByUser_IdAndBoard_Id(account1.getId(), board1.getId());
        assertThat(deletions).isEqualTo(1);
        assertThat(boardAccessRepository.findById(access1.getId())).isNotPresent();
    }

    @Test
    public void deleteByUser_IdAndBoard_Id_deleteNone(){
        int deletions = boardAccessRepository.deleteByUser_IdAndBoard_Id(account1.getId(), board2.getId());
        assertThat(deletions).isEqualTo(0);
        assertThat(boardAccessRepository.findById(access1.getId())).isPresent();
        assertThat(boardAccessRepository.findById(access2.getId())).isPresent();
    }

    @Test
    public void deleteByBoard_Id_deleteOne(){
        int deletions = boardAccessRepository.deleteByBoard_Id(board1.getId());
        assertThat(deletions).isEqualTo(1);
        assertThat(boardAccessRepository.findById(access1.getId())).isNotPresent();
        assertThat(boardRepository.findById(board1.getId())).isPresent();
    }

    @Test
    public void deleteByBoard_Id_deleteNone(){
        int deletions = boardAccessRepository.deleteByBoard_Id(board1.getId() + board2.getId());
        assertThat(deletions).isEqualTo(0);
        assertThat(boardAccessRepository.findById(access1.getId())).isPresent();
        assertThat(boardAccessRepository.findById(access2.getId())).isPresent();
    }



    @AfterEach
    void tearDown() {
        boardAccessRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }
}
