package com.happykanbangroup.happykanban.userdata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardState;
import com.happykanbangroup.happykanban.userdata.dto.BoardStateDTO;

import javax.security.auth.login.AccountNotFoundException;

public interface BoardStateUseCase {
    /**
     * find the BoardState in database with the given board id and user id
     *
     * @param boardId board id
     * @param userId  user id
     * @return BoardStateDTO with the information of found BoardState
     */
    BoardStateDTO findBoardState(long boardId, long userId);

    /**
     * update BoardState with given boardState
     *
     * @param boardStateDTO updated boardState
     * @param boardId       board id
     * @param userId        user id
     * @return updated boardState
     * @throws ColumnNotFoundException  if a collapsed column does not exist
     * @throws AccountNotFoundException if an assignee does not exist
     * @throws LabelNotFoundException   if a label does not exist
     */
    BoardState updateBoardState(BoardStateDTO boardStateDTO, long boardId, long userId)
            throws ColumnNotFoundException, AccountNotFoundException, LabelNotFoundException;
}
