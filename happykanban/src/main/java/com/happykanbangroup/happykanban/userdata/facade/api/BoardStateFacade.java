package com.happykanbangroup.happykanban.userdata.facade.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;

import com.happykanbangroup.happykanban.userdata.dto.BoardStateDTO;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import javax.security.auth.login.AccountNotFoundException;

public interface BoardStateFacade {

    /**
     * send BoardStateDTO with the given board id and user id
     *
     * @param boardId board id
     * @param token   user token
     * @return BoardStateDTO
     */
    BoardStateDTO sendBoardState(long boardId, UsernamePasswordAuthenticationToken token);

    /**
     * update BoardState with given boardState information
     *
     * @param boardStateDTO updated boardState
     * @param boardId       board id
     * @param token         user token
     * @return true,if boardState is updated in database
     */
    boolean updateBoardState(long boardId, BoardStateDTO boardStateDTO, UsernamePasswordAuthenticationToken token) throws ColumnNotFoundException, LabelNotFoundException, AccountNotFoundException;
}
