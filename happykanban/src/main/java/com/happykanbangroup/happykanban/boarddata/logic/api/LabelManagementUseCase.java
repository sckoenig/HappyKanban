package com.happykanbangroup.happykanban.boarddata.logic.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;

import java.util.List;
import java.util.Set;

public interface LabelManagementUseCase {

    /**
     * Creates a new {@link Label} with the given data.
     *
     * @param name    the label's name, must not be null.
     * @param color   the label's color, must not be null and must have the hex color code format
     * @param boardId ID of the board for which the label is created
     * @return the new label
     * @throws BoardNotFoundException if there is no board with the given ID.
     */
    Label createLabel(String name, String color, Long boardId) throws BoardNotFoundException, MalformedColorException;

    /**
     * Updates a {@link Label} identified by its ID.
     *
     * @param lableId the label's ID.
     * @param name    new name for the label, must not be null.
     * @param color   new color for the label, must not be null and must have the hex color code format
     * @throws LabelNotFoundException if there is no label with the given ID.
     */
    Label updateLabel(Long lableId, String name, String color) throws LabelNotFoundException, MalformedColorException;

    /**
     * Deletes the chosen {@link Label}.
     *
     * @param labelId ID of the label that is to be deleted.
     * @throws LabelNotFoundException if there is no label with the given ID.
     */
    List<Long> deleteLabel(Long labelId) throws LabelNotFoundException;

    /**
     * Finds a {@link Label} entity by its ID.
     *
     * @param labelId the Label's ID.
     * @return the label
     * @throws LabelNotFoundException if there is no Label with the given ID.
     */
    Label getLabelById(Long labelId) throws LabelNotFoundException;

    /**
     * Finds all {@link Label} entities that belong to a board.
     *
     * @param boardId the board's ID.
     * @return a list of all found labels.
     * @throws BoardNotFoundException if there is no board with the given ID.
     */
    List<Label> getLabelsForBoard(Long boardId) throws BoardNotFoundException;

    /**
     * Deletes all {@link Label} entities belonging to a board.
     *
     * @param boardId the Board's ID
     */
    void deleteLabelsForBoard(Long boardId);

    /**
     * Finds all {@link Label} entities from a list of IDs.
     *
     * @param labelIds A list of IDs of labels that are to be found
     * @return Set of found labels.
     */
    Set<Label> getLabelsByIds(Set<Long> labelIds);

}
