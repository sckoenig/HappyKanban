package com.happykanbangroup.happykanban.userdata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.common.api.exception.BoardNotFoundException;
import com.happykanbangroup.happykanban.boarddata.facade.api.BoardFacade;
import com.happykanbangroup.happykanban.carddata.facade.impl.CardManagementFacadeImpl;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.common.api.exception.BoardNeedsAdminException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardAccess;
import com.happykanbangroup.happykanban.userdata.facade.api.BoardAccessFacade;
import com.happykanbangroup.happykanban.userdata.dto.MemberDTO;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;

import javax.persistence.EntityManager;
import java.util.List;

import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.ADMIN;
import static com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role.VIEWER;

@Controller
public class BoardAccessFacadeImpl extends AbstractFacade implements BoardAccessFacade {


    private final EntityManager entityManager;
    private final BoardAccessUseCase boardAccessUseCase;
    private final CardManagementFacadeImpl cardManagementFacade;
    private final BoardFacade boardFacade;

    @Autowired
    public BoardAccessFacadeImpl(SimpMessagingTemplate messaging, EntityManager entityManager, BoardAccessUseCase boardAccessUseCase, CardManagementFacadeImpl cardManagementFacade, BoardFacade boardFacade) {
        super(messaging);
        this.entityManager = entityManager;
        this.boardAccessUseCase = boardAccessUseCase;
        this.cardManagementFacade = cardManagementFacade;
        this.boardFacade = boardFacade;
    }

    @Override
    @MessageMapping("/members/{boardID}/invite/{email}")
    public void inviteUser(@Payload Role role, @DestinationVariable("email") String email,
                           @DestinationVariable("boardID") long boardID,
                           @Header("simpUser") UsernamePasswordAuthenticationToken token) throws BoardNotFoundException {
        long operatorId = (long) token.getPrincipal();
        boardAccessUseCase.validateAccess(operatorId, boardID, ADMIN);

        BoardAccess newAccess = boardAccessUseCase.grantAccess(boardID, email, role);

        boardFacade.notifyUpdateBoardsForUser(newAccess.getUser().getId());
        notifyBoardMembersUpdate(boardID);
    }

    @Override
    @MessageMapping("/members/{boardId}/get")
    public void getMembersOfBoard(@DestinationVariable("boardId") long boardId, @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        boardAccessUseCase.validateAccess((Long) token.getPrincipal(), boardId);
        notifyBoardMembersUpdate(boardId);
    }

    @Override
    @MessageMapping("/members/{boardId}/changeRole/{account}")
    public void changeRoleOfUser(@DestinationVariable("boardId") long boardId, @DestinationVariable("account") long userId,
                                 @Payload Role newRole, @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        long operatorId = (long) token.getPrincipal();
        boardAccessUseCase.validateAccess(operatorId, boardId, ADMIN);
        boardAccessUseCase.updateRole(boardId, userId, newRole);
        if (newRole == VIEWER) cardManagementFacade.removeAssigneeFromCardsAndNotify(userId, boardId);
        notifyBoardMembersUpdate(boardId);
    }

    @Override
    @MessageMapping("/members/{boardId}/remove")
    public void removeUserFromBoard(@DestinationVariable("boardId") long boardId, @Payload long userId,
                                    @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        long operatorId = (long) token.getPrincipal();
        boardAccessUseCase.validateAccess(operatorId, boardId, ADMIN);
        boardAccessUseCase.removeUserFromBoard(boardId, userId);
        cardManagementFacade.removeAssigneeFromCardsAndNotify(userId, boardId); // sends over websocket
        boardFacade.notifyUpdateBoardsForUser(userId);
        notifyBoardMembersUpdate(boardId);
    }

    @Override
    @MessageMapping("/members/{boardId}/leave")
    public void leaveBoard(@DestinationVariable("boardId") long boardId,
                           @Header("simpUser") UsernamePasswordAuthenticationToken token, @Payload(required = false) Long adminId) throws BoardNeedsAdminException, BoardNotFoundException {
        long userId = (long) token.getPrincipal();
        boardAccessUseCase.validateAccess(userId, boardId);

        boardAccessUseCase.leaveBoard(boardId, userId, adminId);

        cardManagementFacade.removeAssigneeFromCardsAndNotify(userId, boardId);
        boardFacade.notifyUpdateBoardsForUser(userId);
        notifyBoardMembersUpdate(boardId);
    }

    @Override
    public void notifyBoardMembersUpdate(Long boardId) {
        List<BoardAccess> boardAccesses = boardAccessUseCase.findBoardAccessWithBoardId(boardId);
        List<MemberDTO> members = boardAccesses.stream().map(access -> {
            Account account = access.getUser();
            entityManager.detach(account);
            account.setPassword(""); // TODO: use AccountDTO instead
            return new MemberDTO(account, access.getRole());
        }).toList();
        simpMessagingTemplate.convertAndSend(String.format(BOARD_SUBSCRIPTION_BOARD_ALL_MEMBERS, boardId), members);
    }

}
