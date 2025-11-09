package com.happykanbangroup.happykanban.boarddata.facade.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.AlreadyVotedException;
import com.happykanbangroup.happykanban.boarddata.dto.MoodDTO;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

public interface MoodManagementFacade {

    String QUEUE_MOOD_MOOD_DATA = "/queue/mood/%s/moodData";
    String QUEUE_MOOD_CAN_VOTE = "/queue/mood/%s/canVote";

    /**
     * valuate daily mood once per day with the given mood information.
     *
     * @param mood information for individual mood
     * @throws AlreadyVotedException if the user already voted in that board today
     */
    void addMood(MoodDTO mood, UsernamePasswordAuthenticationToken token) throws AlreadyVotedException;

    /**
     * send back user average Mood information
     *
     * @param boardID ID of the board
     * @param startDate Starting date for range that is used for average
     * @param endDate Ending date for range that is used for average
     */
    void getAverageMood(long boardID, String startDate, String endDate, UsernamePasswordAuthenticationToken token);

    /**
     * Checks whether the user can submit a mood to the board of given id
     *
     * @param boardID the id of the board the user wants to vote on
     */
    void canSubmitMood(long boardID, UsernamePasswordAuthenticationToken token);
}
