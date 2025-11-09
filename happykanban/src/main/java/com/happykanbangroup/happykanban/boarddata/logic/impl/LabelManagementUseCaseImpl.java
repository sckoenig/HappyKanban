package com.happykanbangroup.happykanban.boarddata.logic.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.repo.LabelRepository;
import com.happykanbangroup.happykanban.boarddata.logic.api.BoardManagementUseCase;
import com.happykanbangroup.happykanban.boarddata.logic.api.LabelManagementUseCase;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.entity.Card;
import com.happykanbangroup.happykanban.carddata.dataaccess.api.repo.CardRepository;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Color;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class LabelManagementUseCaseImpl implements LabelManagementUseCase {


    private final BoardManagementUseCase boardManagementUseCase;
    private final LabelRepository labelRepository;
    private final CardRepository cardRepository;

    @Autowired
    public LabelManagementUseCaseImpl(@Lazy BoardManagementUseCase boardManagementUseCase, LabelRepository labelRepository, CardRepository cardRepository) {
        this.boardManagementUseCase = boardManagementUseCase;
        this.labelRepository = labelRepository;
        this.cardRepository = cardRepository;
    }

    @Override
    public Label createLabel(String name, String color, Long boardId) throws BoardNotFoundException, MalformedColorException {
        Assert.notNull(name, "Title can't be null");
        Assert.hasText(name, "Title can't be empty");

        Color extractedColor = new Color(color);
        Board board = boardManagementUseCase.getBoardByBoardId(boardId);

        return labelRepository.save(new Label(name, extractedColor, board));
    }

    @Override
    public Label updateLabel(Long labelId, String name, String color) throws LabelNotFoundException, MalformedColorException {
        Assert.notNull(name, "Title can't be null");
        Assert.hasText(name, "Title can't be empty");

        Color extractedColor = new Color(color);

        Label loadedLabel = labelRepository.findById(labelId).orElseThrow(LabelNotFoundException::new);
        loadedLabel.setColor(extractedColor);
        loadedLabel.setName(name);

        return labelRepository.save(loadedLabel);
    }

    @Override
    @Transactional
    public List<Long> deleteLabel(Long labelId) throws LabelNotFoundException {
        Label label = labelRepository.findById(labelId).orElseThrow(LabelNotFoundException::new);

        List<Card> assignedCards = cardRepository.findCardsByAssignedLabelsId(label.getId());
        List<Long> changedColumnIds = new ArrayList<>();

        // First deletes Label from Cards, then Label itself (many to many) TODO: is this necessary?
        for (Card card : assignedCards){
            card.getAssignedLabels().remove(label);
            changedColumnIds.add(card.getColumn().getId());
            cardRepository.save(card);
        }
        labelRepository.delete(label);

        return changedColumnIds;
    }

    @Override
    public Label getLabelById(Long labelId) throws LabelNotFoundException {
        return labelRepository.findById(labelId).orElseThrow(LabelNotFoundException::new);
    }

    @Override
    public List<Label> getLabelsForBoard(Long boardId) {
        return labelRepository.findLabelsByBoardId(boardId);
    }

    @Override
    public void deleteLabelsForBoard(Long boardId) { //only works after cards are deleted.
        labelRepository.deleteAllLabelsByBoardId(boardId);
    }


    @Override
    public Set<Label> getLabelsByIds(Set<Long> labelIds) {
        return labelRepository.findLabelsByLabelIds(labelIds);
    }
}
