package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.ColumnNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.logic.api.ColumnManagementUseCase;
import com.happykanbangroup.happykanban.boarddata.logic.api.LabelManagementUseCase;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardState;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardAccessRepository;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.BoardStateRepository;
import com.happykanbangroup.happykanban.userdata.dto.BoardStateDTO;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardStateUseCase;
import com.happykanbangroup.happykanban.userdata.logic.api.ManageAccountUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import javax.security.auth.login.AccountNotFoundException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection.DESCENDING;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType.UPDATED;


@Service
public class BoardStateUseCaseImpl implements BoardStateUseCase {

    private final BoardAccessRepository boardAccessRepository;
    private final BoardStateRepository boardStateRepository;
    private final ColumnManagementUseCase columnManagementUseCase;
    private final ManageAccountUseCase manageAccountUseCase;
    private final LabelManagementUseCase labelManagementUseCase;

    @Autowired
    public BoardStateUseCaseImpl(BoardAccessRepository boardAccessRepository, BoardStateRepository boardStateRepository, ColumnManagementUseCase columnManagementUseCase, ManageAccountUseCase manageAccountUseCase, LabelManagementUseCase labelManagementUseCase) {
        this.boardAccessRepository = boardAccessRepository;
        this.boardStateRepository = boardStateRepository;
        this.columnManagementUseCase = columnManagementUseCase;
        this.manageAccountUseCase = manageAccountUseCase;
        this.labelManagementUseCase = labelManagementUseCase;
    }

    @Override
    public BoardStateDTO findBoardState(long boardId, long userId) {
        Optional<BoardAccess> boardAccess = boardAccessRepository.findByUser_IdAndBoard_Id(userId, boardId);
        if (boardAccess.isEmpty()) throw new AccessDeniedException("User has no access to this board!");

        Optional<BoardState> boardState = boardStateRepository.findByBoardAccessId(boardAccess.get().getId());
        if (boardState.isEmpty()) {
            return new BoardStateDTO(Collections.emptySet(), Collections.emptySet(), "",
                    UPDATED, DESCENDING, Collections.emptySet());
        } else {
            BoardState existedBoardState = boardState.get();
            Set<Long> assigneeFilter = existedBoardState.getAssigneeFilter().stream().mapToLong(Account::getId)
                    .boxed().collect(Collectors.toSet());
            if (existedBoardState.isUnassignedFilterIsSet()) {
                assigneeFilter.add(null);
            }
            return new BoardStateDTO(
                    existedBoardState.getVisibleLabelsFilter().stream().mapToLong(Label::getId)
                            .boxed().collect(Collectors.toSet()),
                    assigneeFilter,
                    existedBoardState.getTitleFilter(),
                    existedBoardState.getSortingType(),
                    existedBoardState.getSortingDirection(),
                    existedBoardState.getCollapsedColumns().stream().mapToLong(Column::getId)
                            .boxed().collect(Collectors.toSet())
            );
        }
    }

    @Override
    public BoardState updateBoardState(BoardStateDTO boardStateDTO, long boardId, long userId) throws
            ColumnNotFoundException, AccountNotFoundException, LabelNotFoundException {
        Optional<BoardAccess> boardAccess = boardAccessRepository.findByUser_IdAndBoard_Id(userId, boardId);
        if (boardAccess.isEmpty()) throw new AccessDeniedException("User has no access to this board!");

        Optional<BoardState> boardState = boardStateRepository.findByBoardAccessId(boardAccess.get().getId());
        Set<Column> columnsSet = new HashSet<>();
        for (Long id : boardStateDTO.getCollapsedColumns()) {
            columnsSet.add(columnManagementUseCase.getColumnById(id));
        }
        Set<Label> labelSet = new HashSet<>();
        for (Long id : boardStateDTO.getVisibleLabelsFilter()) {
            labelSet.add(labelManagementUseCase.getLabelById(id));
        }
        Set<Account> accountSet = new HashSet<>();
        boolean containsUnassigned = false;
        for (Long id : boardStateDTO.getAssigneeFilter()) {
            if (id == null) {
                containsUnassigned = true;
            } else {
                Optional<Account> account = manageAccountUseCase.getUserById(id);
                if (account.isEmpty()) throw new AccountNotFoundException();
                accountSet.add(account.get());
            }
        }
        BoardState boardStateEntity = new BoardState(boardAccess.get(), labelSet, accountSet,
                boardStateDTO.getTitleFilter(), containsUnassigned, boardStateDTO.getSortingType(), boardStateDTO.getSortingDirection(),
                columnsSet);

        boardState.ifPresent(state -> boardStateEntity.setId(state.getId()));
        return boardStateRepository.save(boardStateEntity);
    }
}
