package com.happykanbangroup.happykanban.userdata.facade.impl;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.general.facade.api.AbstractFacade;
import com.happykanbangroup.happykanban.userdata.common.api.exception.InvalidPasswordResetRequestException;
import com.happykanbangroup.happykanban.userdata.common.api.exception.UserAlreadyExistException;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.facade.api.BoardAccessFacade;
import com.happykanbangroup.happykanban.userdata.facade.api.ManageAccountFacade;
import com.happykanbangroup.happykanban.userdata.dto.PasswordDTO;
import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import com.happykanbangroup.happykanban.userdata.logic.api.ManageAccountUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import javax.mail.MessagingException;
import javax.persistence.EntityManager;
import javax.security.auth.login.AccountNotFoundException;
import javax.validation.Valid;

import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

@Controller
public class ManageAccountFacadeImpl extends AbstractFacade implements ManageAccountFacade {

    private final ManageAccountUseCase manageAccountUseCase;
    private final BoardAccessUseCase boardAccessUseCase;
    private final BoardAccessFacade boardAccessFacade;
    private final EntityManager entityManager;

    @Autowired
    public ManageAccountFacadeImpl(SimpMessagingTemplate messaging, ManageAccountUseCase manageAccountUseCase, BoardAccessUseCase boardAccessUseCase, BoardAccessFacade boardAccessFacade, EntityManager entityManager) {
        super(messaging);
        this.manageAccountUseCase = manageAccountUseCase;
        this.boardAccessUseCase = boardAccessUseCase;
        this.boardAccessFacade = boardAccessFacade;
        this.entityManager = entityManager;
    }

    @Override
    @MessageMapping("/user/get/{userId}")
    public void getUserById(@DestinationVariable Long userId,
                            @Header("simpUser") UsernamePasswordAuthenticationToken token) throws AccountNotFoundException {
        validateUser(userId, (Long) token.getPrincipal());

        Optional<Account> accountOptional = manageAccountUseCase.getUserById(userId);
        if (accountOptional.isPresent()) {
            Account account = accountOptional.get();
            entityManager.detach(account);
            account.setPassword(""); // Todo use dto instead
            notifyUpdateAccount(account);
        } else {
            throw new AccountNotFoundException();
        }
    }

    @Override
    @MessageMapping("/register")
    @SendToUser("/queue/registered")
    public Long registerNewUserAccount(@Valid Account account) throws UserAlreadyExistException {
        return manageAccountUseCase.registerNewUserAccount(account).getId();
    }

    @Override
    @MessageMapping("/updateAccount")
    @SendToUser("/queue/updatedAccount")
    public Account updateAccount(Account updatedAccount, @Header("simpUser") UsernamePasswordAuthenticationToken token)
            throws UserAlreadyExistException {
        validateUser(updatedAccount.getId(), (Long) token.getPrincipal());

        Account updated = manageAccountUseCase.updateAccount(updatedAccount);
        List<Board> boardsWithAccess = boardAccessUseCase.getAllBoardsAccountHasAccessTo(updated.getId());
        entityManager.detach(updated);
        updated.setPassword("");

        for (Board board : boardsWithAccess) {
            boardAccessFacade.notifyBoardMembersUpdate(board.getId());
        }
        notifyUpdateAccount(updated);
        return updated;
    }

    @Override
    @Transactional
    @MessageMapping("/updatePassword")
    @SendToUser("/queue/updatedPassword")
    public Boolean updatePassword(PasswordDTO password, @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        validateUser(password.getAccountID(), (Long) token.getPrincipal());
        return manageAccountUseCase.updatePassword(password.getAccountID(), password.getOldPassword(), password.getNewPassword());
    }

    @Override
    @MessageMapping("/deleteAccount")
    @SendToUser("/queue/deletedAccount")
    public boolean deleteAccount(Account account, @Header("simpUser") UsernamePasswordAuthenticationToken token) {
        Long accountID = account.getId();
        validateUser(accountID, (Long) token.getPrincipal());

        List<Board> boardsWithAccess = boardAccessUseCase.getAllBoardsAccountHasAccessTo(accountID);
        if (!boardsWithAccess.isEmpty()) { //user must leave boards before deletion is possible
            return false;
        }
        manageAccountUseCase.deleteAccount(account);

        return true;
    }

    private void notifyUpdateAccount(Account account) {
        simpMessagingTemplate.convertAndSend(String.format(ACCOUNT_SUBSCRIPTION_TEMPLATE, account.getId()), account);
    }

    private void validateUser(Long userId, Long sendUserId) {
        if (!userId.equals(sendUserId)) {
            throw new AccessDeniedException("Not allowed to access another User's Account");
        }
    }

    @Override
    @MessageMapping("/forgotPassword")
    public void forgotPassword(String email) {
        try {
            manageAccountUseCase.sendResetPasswordMail(email);
        } catch (Exception ignore) {
            // it is intended to never send an exception to the client
        }
    }

    @Override
    @MessageMapping("/resetPassword/{email}/{resetRequestKey}")
    @SendToUser("/queue/passwordBeenReset")
    public boolean resetPassword(@DestinationVariable("email") String email,
                                 @DestinationVariable("resetRequestKey") String resetRequestKey,
                                 @Payload String newPassword) throws InvalidPasswordResetRequestException, MessagingException {
        return manageAccountUseCase.overridePassword(email, resetRequestKey, newPassword);
    }

}
