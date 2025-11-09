package com.happykanbangroup.happykanban.boarddata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.AlreadyVotedException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Mood;
import com.happykanbangroup.happykanban.boarddata.dto.MoodDTO;
import com.happykanbangroup.happykanban.boarddata.dto.MoodRangeDTO;

import java.util.List;

public interface MoodManagementUseCase {

    /**
     * Save and evaluate daily mood once per day with the given mood information.
     *
     * @param mood   a note for mood, with a comment and a rating between 1-10
     * @param userId the id of the account who votes
     */
    void addMood(MoodDTO mood, long userId) throws AlreadyVotedException;

    /**
     * calculate the change percentage of moods
     *
     * @param moods a list of mood Information
     * @return a percentage value between -100-100
     */
    int calculateMoodCourse(List<Mood> moods);


    /**
     *
     * @param start   the startDate for moodRange
     * @param end     the endDate for moodRange
     * @param boardId ID of the board
     * @return a  MoodRangeDTO, which includes data for these dates
     */
    MoodRangeDTO createAMoodRangeForAPeriod(String start, String end, long boardId);
}
