package com.happykanbangroup.happykanban.boarddata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.dto.LabelDTO;
import com.happykanbangroup.happykanban.boarddata.facade.api.LabelFacade;
import com.happykanbangroup.happykanban.boarddata.logic.api.LabelManagementUseCase;
import com.happykanbangroup.happykanban.carddata.facade.api.CardManagementFacade;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Set;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;

@Controller
public class LabelFacadeImpl extends AbstractFacade implements LabelFacade {

    private final BoardAccessUseCase boardAccessUseCase;
    private final LabelManagementUseCase labelManagementUseCase;
    private final CardManagementFacade cardManagementFacade;

    @Autowired
    public LabelFacadeImpl(SimpMessagingTemplate simpMessagingTemplate, BoardAccessUseCase boardAccessUseCase, LabelManagementUseCase labelManagementUseCase, CardManagementFacade cardManagementFacade) {
        super(simpMessagingTemplate);
        this.boardAccessUseCase = boardAccessUseCase;
        this.labelManagementUseCase = labelManagementUseCase;
        this.cardManagementFacade = cardManagementFacade;
    }

    @Override
    @MessageMapping("/labels/create")
    public void createLabel(LabelDTO label, UsernamePasswordAuthenticationToken token)
            throws BoardNotFoundException, MalformedColorException {
        Long userId = (Long) token.getPrincipal();
        Long boardId = label.getBoardId();
        boardAccessUseCase.validateAccess(userId, boardId, ADMIN);

        labelManagementUseCase.createLabel(label.getName(), label.getColor(), boardId);

        notifyUpdateLabelsForBoard(boardId);
    }

    @Override
    @MessageMapping("/labels/update")
    public void updateLabel(LabelDTO label, UsernamePasswordAuthenticationToken token)
            throws BoardNotFoundException, LabelNotFoundException, MalformedColorException {
        Long userId = (Long) token.getPrincipal();
        Long boardId = label.getBoardId();
        boardAccessUseCase.validateAccess(userId, boardId, ADMIN);

        labelManagementUseCase.updateLabel(label.getLabelId(), label.getName(), label.getColor());

        notifyUpdateLabelsForBoard(boardId);
    }

    @Override
    @MessageMapping("/labels/delete")
    public void deleteLabel(Long labelId, UsernamePasswordAuthenticationToken token)
            throws LabelNotFoundException, BoardNotFoundException {
        Long userId = (Long) token.getPrincipal();
        Label label = labelManagementUseCase.getLabelById(labelId);
        Long boardId = label.getBoard().getId();

        boardAccessUseCase.validateAccess(userId, boardId, ADMIN);

        List<Long> changedColumns = labelManagementUseCase.deleteLabel(labelId);

        notifyUpdateLabelsForBoard(boardId); //update LabelList

        for (Long id : changedColumns){ //Update Cards that lost Label
            cardManagementFacade.notifyUpdateCardsInColumn(boardId, id);
        }
    }

    @Override
    @MessageMapping("/labels/getAll")
    public void getAllLabelsForBoard(Long boardId, UsernamePasswordAuthenticationToken token)
            throws BoardNotFoundException {
        Long userId = (Long) token.getPrincipal();
        boardAccessUseCase.validateAccess(userId, boardId);

        notifyUpdateLabelsForBoard(boardId);
    }

    public Set<Label> getLabelsFromSetOfLabelIds(Set<Long> labelIds){
        return labelManagementUseCase.getLabelsByIds(labelIds);
    }

    @Override //for board deletion because there is no cascade.
    public void deleteAllLabelsForBoard(Long boardId) {
        labelManagementUseCase.deleteLabelsForBoard(boardId);
    }

    public void notifyUpdateLabelsForBoard(Long boardId) throws BoardNotFoundException{
        List<Label> labelsForBoard = labelManagementUseCase.getLabelsForBoard(boardId);
        simpMessagingTemplate.convertAndSend(String.format(LABEL_SUBSCRIPTION_DESTINATION_TEMPLATE, boardId), labelsForBoard);
    }

}
