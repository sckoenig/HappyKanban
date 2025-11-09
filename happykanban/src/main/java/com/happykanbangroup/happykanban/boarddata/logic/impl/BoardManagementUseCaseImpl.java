package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.BoardRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.boarddata.logic.api.LabelManagementUseCase;
import com.happykanbangroup.happykanban.carddata.logic.api.CardManagementUseCase;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;

@Service
public class BoardManagementUseCaseImpl implements BoardManagementUseCase {

    private final LabelManagementUseCase labelUseCase;
    private final BoardRepository boardRepo;
    private final BoardAccessUseCase boardAccessUseCase;
    private final CardManagementUseCase cardManagementUseCase;

    @Autowired
    public BoardManagementUseCaseImpl(BoardRepository boardRepo, BoardAccessUseCase boardAccessUseCase, LabelManagementUseCase labelUseCase, CardManagementUseCase cardManagementUseCase) {
        this.boardRepo = boardRepo;
        this.boardAccessUseCase = boardAccessUseCase;
        this.labelUseCase = labelUseCase;
        this.cardManagementUseCase = cardManagementUseCase;
    }

    @Override
    public Board createBoard(@NotBlank @NotNull String title, Long creator) {
        Board newBoard = boardRepo.save(new Board(title));
        boardAccessUseCase.grantAccess(newBoard, creator, ADMIN);
        return newBoard;
    }

    @Override
    public Board updateBoard(Board board) throws BoardNotFoundException {
        Assert.notNull(board, "Board that is going to be updated can't be Null");
        boardRepo.findById(board.getId()).orElseThrow(BoardNotFoundException::new);
        return boardRepo.save(board);
    }

    @Override
    @Transactional
    public void deleteBoard(Long id) throws BoardNotFoundException {
        Board boardToDelete = boardRepo.findById(id).orElseThrow(BoardNotFoundException::new);
        boardAccessUseCase.removeAllUserFromBoard(id);
        cardManagementUseCase.deleteAllCardsForBoard(id);
        labelUseCase.deleteLabelsForBoard(id); //no cascading delete for Labels -> delete Cards, then Labels.
        boardRepo.delete(boardToDelete);
    }

    @Override
    public List<Board> getBoardsForUser(Long id) {
        return boardRepo.findBoardsByUserId(id);
    }

    @Override
    public Board getBoardByBoardId(Long id) throws BoardNotFoundException {
        return boardRepo.findById(id).orElseThrow(BoardNotFoundException::new);
    }
}
