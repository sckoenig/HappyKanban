package com.happykanbangroup.happykanban.userdata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Represents a repository for the management of {@link BoardAccess} entities in a database.
 */

public interface BoardAccessRepository extends JpaRepository<BoardAccess, Long> {

  /**
   * Returns all {@link BoardAccess} entities with given boardId.
   *
   * @param boardId ID of the board
   * @return all found BoardAccess
   */
  List<BoardAccess> findByBoard_Id(Long boardId);

  /**
   * Returns all {@link BoardAccess} entities with given userId.
   *
   * @param userId ID of the Account
   * @return all found BoardAccess
   */
  List<BoardAccess> findByUser_Id(Long userId);

  /**
   * Checks whether there is a {@link BoardAccess} entity with given user is and board id
   * @param userId the id of the user
   * @param boardId the id of the board
   * @return true if the user have access to the specified board
   */
  @Query("select (count(b) > 0) from BoardAccess b where b.user.id = ?1 and b.board.id = ?2")
  boolean existsByUser_IdAndBoard_Id(Long userId, Long boardId);

  /**
   * Finds the {@link BoardAccess} entity with given user is and board id
   * @param userId the id of the user
   * @param boardId the id of the board
   * @return the found access or an empty optional if no such exists
   */
  Optional<BoardAccess> findByUser_IdAndBoard_Id(Long userId, Long boardId);

  /**
   * Updates the value of {@link BoardAccess#lastMoodSubmit} of the {@link BoardAccess}
   * entity with given user is and board id
   * @param lastMoodSubmit the date to set the {@link BoardAccess#lastMoodSubmit} value to
   * @param userId the id of the user
   * @param boardId the id of the board
   * @return the found access or an empty optional if no such exists
   */
  @SuppressWarnings("JavadocReference")
  @Transactional
  @Modifying
  @Query("update BoardAccess b set b.lastMoodSubmit = ?1 where b.user.id = ?2 and b.board.id = ?3")
  int updateLastMoodSubmitByUser_IdAndBoard_Id(@NonNull LocalDate lastMoodSubmit, long user, long board);


  /**
   * Removes the {@link BoardAccess} for given user to given board
   * @param userID the id of the account that should lose access
   * @param boardId the id of the board the user should lose access to
   * @return the number of deleted {@link BoardAccess}s
   */
  @Transactional
  @Modifying
  @Query("delete from BoardAccess b where b.user.id = ?1 and b.board.id = ?2")
  int deleteByUser_IdAndBoard_Id(Long userID, Long boardId);

  /**
   * Removes all {@link BoardAccess} entities with given boardId.
   * @param boardId the id of the board
   * @return the number of deleted {@link BoardAccess}s
   */
  @Transactional
  @Modifying
  @Query("delete from BoardAccess b where b.board.id = ?1")
  int deleteByBoard_Id(Long boardId);

}
