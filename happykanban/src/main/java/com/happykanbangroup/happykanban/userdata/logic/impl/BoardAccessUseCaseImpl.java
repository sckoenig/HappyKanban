package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardNeedsAdminException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.VIEWER;

@Service
public class BoardAccessUseCaseImpl implements BoardAccessUseCase {

    private final BoardAccessRepository boardAccessRepository;
    private final AccountRepository accountRepository;
    private final BoardManagementUseCase boardManagementUseCase;

    @Autowired
    public BoardAccessUseCaseImpl(BoardAccessRepository boardAccessRepository, AccountRepository accountRepository, @Lazy BoardManagementUseCase boardManagementUseCase) {
        this.boardAccessRepository = boardAccessRepository;
        this.accountRepository = accountRepository;
        this.boardManagementUseCase = boardManagementUseCase;
    }

    @Override
    public BoardAccess grantAccess(long boardId, String email, Role role) throws BoardNotFoundException {
        Optional<Account> accountOptional = accountRepository.findAccountByEmail(email);
        Board board = boardManagementUseCase.getBoardByBoardId(boardId);
        if (accountOptional.isEmpty()) throw new AccessDeniedException("There is no user with the given Email!");
        return grantAccess(board, accountOptional.get().getId(), role);
    }

    @Override
    public BoardAccess grantAccess(Board board, long userId, Role role) {
        Account account = accountRepository.getById(userId);
        long boardId = board.getId();
        Optional<BoardAccess> accessOpt = boardAccessRepository.findByUser_IdAndBoard_Id(userId, boardId);
        return accessOpt.orElseGet(() -> boardAccessRepository.save(new BoardAccess(account, board, role, null)));
    }

    @Override
    public List<Account> getAccountsWhoHaveAccessToBoard(long boardId) {
        return boardAccessRepository.findByBoard_Id(boardId).stream()
                .map(BoardAccess::getUser).toList();
    }

    @Override
    public List<Board> getAllBoardsAccountHasAccessTo(Long userId) {
        return boardAccessRepository.findByUser_Id(userId).stream()
                .map(BoardAccess::getBoard).toList();
    }

    @Override
    public void leaveBoard(long boardId, long userId, Long newAdmin) throws BoardNeedsAdminException, BoardNotFoundException {
        List<BoardAccess> members = findBoardAccessWithBoardId(boardId);

        if (newAdmin != null) {
            updateRole(boardId, newAdmin, ADMIN);
        } else if (members.size() > 1 && members.stream().noneMatch(e -> e.getUser().getId() != userId
                && e.getRole() == ADMIN)) {
            throw new BoardNeedsAdminException();
        }
        removeUserFromBoard(boardId, userId);
        if (members.size() == 1) {// was last member
            boardManagementUseCase.deleteBoard(boardId);
        }
    }

    @Override
    public void markMoodVote(long userId, long boardId) {
        int changed = boardAccessRepository.updateLastMoodSubmitByUser_IdAndBoard_Id(LocalDate.now(), userId, boardId);
        if (changed == 0) throw new NoSuchElementException();
    }

    @Override
    public boolean canVote(long userId, long boardId) {
        BoardAccess access = validateAccess(userId, boardId);

        LocalDate lastVote = access.getLastMoodSubmit();
        return lastVote == null ||
                lastVote.isBefore(LocalDate.now());
    }

    @Override
    public int removeAllUserFromBoard(long boardId) {
        return boardAccessRepository.deleteByBoard_Id(boardId);
    }

    @Override
    public List<BoardAccess> findBoardAccessWithBoardId(long boardId) {
        return boardAccessRepository.findByBoard_Id(boardId);
    }

    @Override
    public void updateRole(long boardId, long userId, Role role) {
        BoardAccess boardAccess = validateAccess(userId, boardId);
        boardAccess.setRole(role);
        boardAccessRepository.save(boardAccess);
    }

    @Override
    public void removeUserFromBoard(long boardId, long userId) {
        boardAccessRepository.deleteByUser_IdAndBoard_Id(userId, boardId);
    }

    @Override
    public BoardAccess validateAccess(long userId, long boardId) {
        return validateAccess(userId, boardId, VIEWER);
    }

    @Override
    public BoardAccess validateAccess(long userId, long boardId, Role role) {
        Optional<BoardAccess> accessOpt = boardAccessRepository.findByUser_IdAndBoard_Id(userId, boardId);
        if (accessOpt.isEmpty()) {
            throw new AccessDeniedException(String.format("No access to the board %s!", +boardId));
        }
        BoardAccess access = accessOpt.get();
        if (access.getRole().getPriority() < role.getPriority()) {
            throw new AccessDeniedException(String.format("has lower role-priority than the required priority to the board %s!", +boardId));
        }
        return access;
    }
}
