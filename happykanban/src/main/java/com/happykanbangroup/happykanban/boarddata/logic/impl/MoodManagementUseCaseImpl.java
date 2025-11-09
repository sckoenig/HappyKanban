package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.AlreadyVotedException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Mood;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.MoodRepository;
import com.happykanbangroup.happykanban.boarddata.dto.MoodDTO;
import com.happykanbangroup.happykanban.boarddata.dto.MoodRangeDTO;
import com.happykanbangroup.happykanban.boarddata.logic.api.MoodManagementUseCase;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MoodManagementUseCaseImpl implements MoodManagementUseCase {

    private final MoodRepository moodRepository;
    private final BoardRepository boardRepository;
    private final BoardAccessUseCase boardAccessUseCase;

    @Autowired
    public MoodManagementUseCaseImpl(MoodRepository moodRepository, BoardRepository boardRepository, BoardAccessUseCase boardAccessUseCase) {
        this.moodRepository = moodRepository;
        this.boardRepository = boardRepository;
        this.boardAccessUseCase = boardAccessUseCase;
    }

    @Override
    public void addMood(MoodDTO mood, long userId) throws AlreadyVotedException {
        if (!boardAccessUseCase.canVote(userId, mood.getBoardId())) {
            throw new AlreadyVotedException();
        }

        Optional<Mood> moodOptional = moodRepository.findByDateEqualsAndBoard_IdEquals(LocalDate.now(), mood.getBoardId());
        String comment = mood.getComment();
        int vote = mood.getVoting();
        long boardId = mood.getBoardId();
        if (moodOptional.isPresent()) {
            Mood savedMood = moodOptional.get();
            int newVoteCount = savedMood.getVoteCount() + 1;
            double average = (vote + savedMood.getAverage() * savedMood.getVoteCount()) / newVoteCount;
            savedMood.setAverage(average);
            savedMood.setVoteCount(newVoteCount);
            if (comment != null && !comment.isBlank()) {
                savedMood.getComments().add(comment);
            }
            moodRepository.save(savedMood);
        } else {
            Optional<Board> board = boardRepository.findById(boardId);
            if (board.isPresent()) {
                List<String> comments = new ArrayList<>();
                if (comment != null && !comment.isBlank()) {
                    comments.add(comment);
                }
                Mood moodEntity = new Mood(LocalDate.now(), 1, vote, comments, board.get());
                moodRepository.save(moodEntity);
            }
        }
        boardAccessUseCase.markMoodVote(userId, mood.getBoardId());
    }

    public MoodRangeDTO createAMoodRangeForAPeriod(String start, String end, long boardId){
        LocalDate startDate = LocalDate.parse(start);
        LocalDate endDate = LocalDate.parse(end);
        List<Mood> moods = moodRepository.findByDateBetweenAndBoard_IdEqualsOrderByDate(startDate, endDate, boardId);
        int moodCourse = calculateMoodCourse(moods);
        MoodRangeDTO moodRangeDTO = new MoodRangeDTO(moods);
        moodRangeDTO.setMoodCourse(moodCourse);
        return moodRangeDTO;
    }

    @Override
    public int calculateMoodCourse(List<Mood> moods) {
        int numOfMood = moods.size();
        if (numOfMood == 0) return 0;
        double averageOfLastMood = moods.get(numOfMood - 1).getAverage();
        double averageOfFirstMood = moods.get(0).getAverage();
        return (int) Math.round(100* ((averageOfLastMood / averageOfFirstMood) - 1));
    }
}
