package com.happykanbangroup.happykanban.userdata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardNeedsAdminException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;

import java.util.List;
import java.util.NoSuchElementException;


public interface BoardAccessUseCase {
    /**
     * Grants an account access to a specific board
     *
     * @param boardId the id of the board to grant access to
     * @param email   the user email to grant the access
     * @param role    the role to grant
     * @return the created {@link BoardAccess}
     */
    BoardAccess grantAccess(long boardId, String email, Role role) throws BoardNotFoundException;

    BoardAccess grantAccess(Board boardId, long userId, Role role);

    /**
     * Finds all {@link Account}s that have access to the board of given id
     *
     * @param boardId the id the board the accounts should have access to
     * @return a list of all {@link Account}s that have access to the specified board
     */
    List<Account> getAccountsWhoHaveAccessToBoard(long boardId);

    /**
     * Finds all {@link Board}s an {@link Account} has access to.
     *
     * @param userId the id the account
     * @return a list of all {@link Board}s the account has access to.
     */
    List<Board> getAllBoardsAccountHasAccessTo(Long userId);


    /**
     * Validates whether the account of given id has access to the board of given id
     *
     * @param userId  the id of the user
     * @param boardId the id of the account
     */
    BoardAccess validateAccess(long userId, long boardId);

    /**
     * Validates whether the account of given id has access to the board of given id and the given role.
     *
     * @param userId  the id of the user
     * @param boardId the id of the account
     * @param role    the role the at least needs to have
     * @return the BoardAccess if valid
     */
    BoardAccess validateAccess(long userId, long boardId, Role role);

    /**
     * Removes the access to a board for specified user
     *
     * @param userId  thew id of the user
     * @param boardId the id of the board
     */

    void leaveBoard(long boardId, long userId, Long newAdmin) throws BoardNeedsAdminException, BoardNotFoundException;

    /**
     * Removes all {@link BoardAccess} entities pointing to the board of given id.
     * Thereby, removes the access from all users to the board.
     *
     * @param boardId the id of the board
     * @return the number of deleted {@link BoardAccess}s
     */
    int removeAllUserFromBoard(long boardId);

    /**
     *
     * @param boardId an id of board
     * @return a list of boardAccess with the given board ID
     */
    List<BoardAccess> findBoardAccessWithBoardId(long boardId);


    /**
     * give user with given userId the given role in the board with the given board id.
     *
     * @param boardId id of board
     * @param userId  id of user
     * @param role    new given role
     */
    void updateRole(long boardId, long userId, Role role);

    /**
     * remove user with the given userId in board with the given boardId.
     *
     * @param boardId id of board
     * @param userId  id of user
     */
    void removeUserFromBoard(long boardId, long userId);

    /**
     * Sets the {@link BoardAccess#lastMoodSubmit} of the boardAccess with given user and board id to current date
     * to save that a user has voted
     *
     * @param userId  the holder of the access
     * @param boardId the board the user voted the mood to
     * @throws NoSuchElementException if no entity was updated
     */
    @SuppressWarnings("JavadocReference")
    void markMoodVote(long userId, long boardId);

    /**
     * Checks whether a user can submit a mood to the board of given id
     *
     * @param userId  the id of the account to check for
     * @param boardId the id of the board the user wants to vote on
     * @return whether the user have access and can vote
     */
    boolean canVote(long userId, long boardId);
}
