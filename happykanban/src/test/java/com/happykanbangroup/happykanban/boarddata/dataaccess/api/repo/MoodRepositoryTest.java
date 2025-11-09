package com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Mood;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoodRepositoryTest extends BaseTest {
    @Autowired
    MoodRepository moodRepository;
    @Autowired
    BoardRepository boardRepository;

    @Autowired
    BoardAccessUseCase boardAccessUseCase;

    @Autowired
    private BoardAccessRepository boardAccessRepository;
    @Autowired
    private AccountRepository accountRepository;
    Board savedBoard1;
    Mood mood1;
    Mood mood2;
    LocalDate localDate;

    @BeforeEach
    public void setUpAll() {
        savedBoard1 = boardRepository.save(new Board("board1"));
        Account user = new Account("hui@gmail.com", "surname", "name", "password", "picture");
        accountRepository.save(user);
        boardAccessRepository.save(new BoardAccess(user, savedBoard1, Role.ADMIN, null));
        localDate = LocalDate.now();
        List<String> comments = new ArrayList<>();
        mood1 = new Mood(localDate, 8, 7.00, comments, savedBoard1);
        mood2 = new Mood(localDate.plusDays(1), 8, 7.00, comments, savedBoard1);
        moodRepository.save(mood1);
        moodRepository.save(mood2);
    }

    @AfterEach
    public void tearDownAll() {
        moodRepository.deleteAll();
        boardAccessRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void findByDateEqualsAndBoard_IdEquals() {
        Optional<Mood> result = moodRepository.findByDateEqualsAndBoard_IdEquals(localDate, savedBoard1.getId());
        assertTrue(result.isPresent());
        assertEquals(savedBoard1.getId(), result.get().getBoard().getId());
        assertEquals(localDate, result.get().getDate());
    }

    @Test
    void findByDateBetweenAndBoard_IdEqualsOrderByDate() {
        List<Mood> result = moodRepository.findByDateBetweenAndBoard_IdEqualsOrderByDate(localDate, localDate.plusDays(1), savedBoard1.getId());
        assertEquals(2, result.size());
        assertEquals(mood1, result.get(0));
        assertEquals(mood2, result.get(1));
    }
}