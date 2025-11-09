package com.happykanbangroup.happykanban.boarddata.facade.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.security.Principal;

public interface BoardFacade {

    String BOARD_SUBSCRIPTION_DESTINATION_TEMPLATE = "/topic/privateForUser/%s/boards/all";

    /**
     * create a board with title and grants the account of the current session access to it
     *
     * @param title         the title of the board
     * @param accessorToken the token of the current session
     * @return the created board
     */
    Board createBoard(String title, UsernamePasswordAuthenticationToken accessorToken);

    /**
     * Request a sending of the users own boards
     * to its private board destination
     *
     * @param accessorToken the token of the current session
     */
    void getBoardsForUser(UsernamePasswordAuthenticationToken accessorToken);

    /**
     * delete a board with given id and sends the new
     * board list via {@link #notifyUpdateBoardsForUser}
     * to the user
     *
     * @param id    id of the board to delete
     * @param token the token of the current session
     * @throws BoardNotFoundException if there is no board with the given ID.
     */
    void deleteBoard(Long id, UsernamePasswordAuthenticationToken token) throws BoardNotFoundException;

    /**
     * update the given board
     *
     * @param board  board with update information
     * @param userID principal containing the id of the user who accesses this method
     * @throws BoardNotFoundException if there is no board with the given ID.
     */
    void updateBoard(Board board, Principal userID) throws BoardNotFoundException;

    /**
     * Fetches all boards the given user has access to and
     * send it to the user private subscription destination
     *
     * @param userId the id of the user to fetch the board for
     *               and send the board to
     */
    void notifyUpdateBoardsForUser(Long userId);
}
