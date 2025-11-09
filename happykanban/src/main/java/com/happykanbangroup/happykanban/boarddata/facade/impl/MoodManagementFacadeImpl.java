package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.AlreadyVotedException;
import com.happykanbangroup.happykanban.boarddata.dto.MoodDTO;
import com.happykanbangroup.happykanban.boarddata.facade.api.MoodManagementFacade;
import com.happykanbangroup.happykanban.boarddata.dto.MoodRangeDTO;
import com.happykanbangroup.happykanban.boarddata.logic.api.MoodManagementUseCase;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

@Controller
public class MoodManagementFacadeImpl extends AbstractFacade implements MoodManagementFacade {

    private final MoodManagementUseCase moodManagementUseCase;
    private final BoardAccessUseCase boardAccessUseCase;

    @Autowired
    public MoodManagementFacadeImpl(MoodManagementUseCase moodManagementUseCase, SimpMessagingTemplate simpMessagingTemplate, BoardAccessUseCase boardAccessUseCase) {
        super(simpMessagingTemplate);
        this.moodManagementUseCase = moodManagementUseCase;
        this.boardAccessUseCase = boardAccessUseCase;
    }

    @Override
    @MessageMapping("/mood/add")
    public void addMood(MoodDTO mood, @Header("simpUser") UsernamePasswordAuthenticationToken token) throws AlreadyVotedException {
        long userId = (long) token.getPrincipal();
        long boardId = mood.getBoardId();
        boardAccessUseCase.validateAccess(userId, boardId);

        moodManagementUseCase.addMood(mood, userId);
    }

    @Override
    @MessageMapping("/mood/{boardID}/get/{start}/{end}")
    public void getAverageMood(@DestinationVariable("boardID") long boardID, @DestinationVariable("start") String startDate,
                               @DestinationVariable("end") String endDate,
                               @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        boardAccessUseCase.validateAccess((long) token.getPrincipal(), boardID);
        MoodRangeDTO payload = moodManagementUseCase.createAMoodRangeForAPeriod(startDate, endDate, boardID);
        simpMessagingTemplate.convertAndSendToUser(token.getPrincipal().toString(), String.format(QUEUE_MOOD_MOOD_DATA, boardID),
                payload);
    }

    @Override
    @MessageMapping("/mood/{boardID}/canVote")
    public void canSubmitMood(@DestinationVariable("boardID") long boardID, @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        simpMessagingTemplate.convertAndSendToUser(token.getPrincipal().toString(), String.format(QUEUE_MOOD_CAN_VOTE, boardID),
                boardAccessUseCase.canVote((long) token.getPrincipal(), boardID));
    }
}
