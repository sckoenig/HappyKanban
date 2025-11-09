package com.happykanbangroup.happykanban.boarddata.facade.api;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.LabelNotFoundException;
import com.happykanbangroup.happykanban.boarddata.common.api.exception.MalformedColorException;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.boarddata.dto.LabelDTO;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Set;

public interface LabelFacade {

    String LABEL_SUBSCRIPTION_DESTINATION_TEMPLATE = "/topic/privateForBoard/%s/labels/all";

    /**
     * Creates a new {@link Label} from a {@link LabelDTO}.
     *
     * @param label a LabelDTO with details necessary for creating a new label.
     * @param token Token with authentication details
     * @throws BoardNotFoundException if there is no board with the given ID.
     * @throws MalformedColorException if the given color is invalid.
     */
    void createLabel(LabelDTO label, UsernamePasswordAuthenticationToken token) throws BoardNotFoundException, MalformedColorException;

    /**
     * Updates a {@link Label} with the data in the {@link LabelDTO}.
     *
     * @param label a LabelDTO with details necessary for updating
     * @param token Token with authentication details
     * @throws BoardNotFoundException if there is no board with the given ID.
     * @throws LabelNotFoundException if there is no label with the given ID.
     * @throws MalformedColorException if the given color is invalid.
     */
    void updateLabel(LabelDTO label, UsernamePasswordAuthenticationToken token) throws BoardNotFoundException, LabelNotFoundException, MalformedColorException;

    /**
     * Deletes the label with the given ID.
     *
     * @param labelId ID of the label that is to be deleted.
     * @param token   Token with authentication details
     * @throws LabelNotFoundException if there is no label with the given ID.
     */
    void deleteLabel(Long labelId, UsernamePasswordAuthenticationToken token) throws LabelNotFoundException, BoardNotFoundException;

    /**
     * Finds all {@link Label} entities for a board.
     *
     * @param boardId the Board's ID.
     * @param token   Token with authentication details
     * @throws BoardNotFoundException if there is no board with the given ID.
     */
    void getAllLabelsForBoard(Long boardId, UsernamePasswordAuthenticationToken token) throws BoardNotFoundException;

    /**
     * Deletes all {@link Label} entities linked to a board.
     *
     * @param boardId the Board's ID
     */
    void deleteAllLabelsForBoard(Long boardId);

    /**
     * Finds a Set of {@link Label} entities from a List of label IDs.
     *
     * @param labelIds IDs of Labels that are to be found
     * @return Set of found labels
     */
    Set<Label> getLabelsFromSetOfLabelIds(Set<Long> labelIds);

}
