package com.happykanbangroup.happykanban.userdata.facade.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardNeedsAdminException;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

public interface BoardAccessFacade {
    String BOARD_SUBSCRIPTION_BOARD_ALL_MEMBERS = "/topic/privateForBoard/%s/members/all";

    /**
     * Grants a user with given email access to the board of given id with the role
     * {@link com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role#VIEWER}
     *
     * @param role    the role the invited user should have in the board of given id
     * @param email   the e-mail address of the account that should grant the access
     * @param boardID the id of the board the account should grant access to
     */
    void inviteUser(Role role, String email, long boardID, UsernamePasswordAuthenticationToken token) throws BoardNotFoundException;

    /**
     * Finds all accounts that have access to the board of given id
     * and sends it to the board's private subscription destination
     *
     * @param boardId the id of the board the accounts should have access to
     */
    void notifyBoardMembersUpdate(Long boardId);

    /**
     * Finds all accounts that have access to the board of given id
     * and sends it to the user via the board's private subscription destination.
     *
     * @param boardId the id of the board to get the members for
     */
    void getMembersOfBoard(long boardId, UsernamePasswordAuthenticationToken token);

    /**
     * Change the role of a user
     *
     * @param boardId the id of the board the role of the account should be changed
     * @param userId  the id of the account to change the access of
     * @param newRole the new role of the account
     */
    void changeRoleOfUser(long boardId, long userId, Role newRole, UsernamePasswordAuthenticationToken token);

    /**
     * Revokes a user's access to a board
     *
     * @param boardId the id of the board to remove the account from
     * @param userId  the id of the account to be removed
     */
    void removeUserFromBoard(long boardId, long userId, UsernamePasswordAuthenticationToken token);

    /**
     * Removes the own access to a board and deletes the board if the last user leaves.
     * May change the role of another specified member to {@link Role#ADMIN}
     *
     * @param boardId the id of the board to remove the account from
     * @param adminId the id of the account of the member that should become an admin
     * @throws BoardNeedsAdminException if the board would exist without admin if the last admin leaves and do not specify a new admin
     */
    void leaveBoard(@DestinationVariable("boardId") long boardId, @Header("simpUser") UsernamePasswordAuthenticationToken token, @Payload Long adminId) throws BoardNeedsAdminException, BoardNotFoundException;
}
