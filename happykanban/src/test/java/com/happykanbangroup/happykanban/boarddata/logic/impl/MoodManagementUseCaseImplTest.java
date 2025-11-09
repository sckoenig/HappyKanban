package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.AlreadyVotedException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Mood;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.MoodRepository;
import com.happykanbangroup.happykanban.boarddata.dto.MoodDTO;
import com.happykanbangroup.happykanban.boarddata.dto.MoodRangeDTO;
import com.happykanbangroup.happykanban.boarddata.logic.api.MoodManagementUseCase;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MoodManagementUseCaseImplTest extends BaseTest {
    @Autowired
    MoodRepository moodRepository;
    @Autowired
    BoardRepository boardRepository;

    @Autowired
    BoardAccessUseCase boardAccessUseCase;

    @Autowired
    private MoodManagementUseCase moodManagementUseCase;
    @Autowired
    private BoardAccessRepository boardAccessRepository;
    @Autowired
    private AccountRepository accountRepository;
    Board savedBoard1;
    Mood savedMood;
    Mood notsaved;
    LocalDate localDate;
    List<String> comments;
    Account savedUser;
    @BeforeEach
    public void setUpAll() {
        savedBoard1 = boardRepository.save(new Board("board1"));
        Account user = new Account("hui@gmail.com", "surname", "name", "password", "picture");
        savedUser = accountRepository.save(user);
        boardAccessRepository.save(new BoardAccess(user, savedBoard1, Role.ADMIN, null));
        localDate = LocalDate.now();
        comments = new ArrayList<>();
        notsaved = new Mood(localDate,8, 7.00, comments, savedBoard1);
        notsaved.setId(100L);
    }

    @AfterEach
    public void tearDownAll() {
        moodRepository.deleteAll();
        boardAccessRepository.deleteAll();
        boardRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Test
    void addMoodIfMoodSaved() throws AlreadyVotedException {
        savedMood = moodRepository.save( new Mood(localDate, 8, 7.00, comments, savedBoard1));
        MoodDTO mood = new MoodDTO(7, "Comment", savedBoard1.getId());
        moodManagementUseCase.addMood(mood,savedUser.getId() );
        Optional<Mood> moodOptional = moodRepository.findById(savedMood.getId());
        assertThat(moodOptional).isPresent();
        assertEquals(7, moodOptional.get().getAverage());
        assertEquals(1, moodOptional.get().getComments().size());
        assertEquals("Comment", moodOptional.get().getComments().get(0));
    }

    @Test
    void addMoodIfMoodNotSaved() throws AlreadyVotedException {
        MoodDTO mood = new MoodDTO(8, "Comment2", savedBoard1.getId());
        moodManagementUseCase.addMood(mood, savedUser.getId());
        Optional<Mood> moodOptional = moodRepository.findByDateEqualsAndBoard_IdEquals(LocalDate.now(), mood.getBoardId());
        assertThat(moodOptional).isPresent();
        assertEquals(8, moodOptional.get().getAverage());
        assertEquals(1, moodOptional.get().getComments().size());
        assertEquals("Comment2", moodOptional.get().getComments().get(0));
    }

    @Test
    void createMoodRangeForPeriod(){
        LocalDate start = LocalDate.parse("2020-01-01");
        comments.add("comment");
        moodRepository.save( new Mood(start, 8, 7.00, comments, savedBoard1));
        moodRepository.save( new Mood(start.plusDays(1), 8, 7.00, comments, savedBoard1));
        moodRepository.save( new Mood(start.plusDays(2), 8, 7.00, comments, savedBoard1));
        MoodRangeDTO result = moodManagementUseCase.createAMoodRangeForAPeriod("2020-01-01", "2020-01-03", savedBoard1.getId());
        assertEquals(0, result.getMoodCourse());
        assertEquals(3, result.getComments().size());
        assertEquals(3, result.getDays().size());
        assertEquals(24, result.getVoteCount());
        assertEquals(7, result.getAverage());
    }

    @Test
    void calculateMoodCourse(){
        Mood mood1 = new Mood(localDate, 8, 7.00, comments, savedBoard1);
        Mood mood2 = new Mood(localDate.plusDays(1), 8, 7.00, comments, savedBoard1);
        Mood mood3 = new Mood(localDate.plusDays(2), 8, 7.00, comments, savedBoard1);
        int result = moodManagementUseCase.calculateMoodCourse(List.of(mood1, mood2, mood3));
        assertEquals(0, result);
    }

}