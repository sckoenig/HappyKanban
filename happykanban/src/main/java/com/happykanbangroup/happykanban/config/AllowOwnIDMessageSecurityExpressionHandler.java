package com.happykanbangroup.happykanban.config;

import com.happykanbangroup.happykanban.userdata.logic.api.BoardAccessUseCase;
import com.happykanbangroup.happykanban.userdata.logic.api.WebSocketAuthenticatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.security.access.expression.SecurityExpressionOperations;
import org.springframework.security.core.Authentication;
import org.springframework.security.messaging.access.expression.DefaultMessageSecurityExpressionHandler;
import org.springframework.security.messaging.access.expression.MessageSecurityExpressionRoot;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Class to add custom connection access checks
 */
@Service
public class AllowOwnIDMessageSecurityExpressionHandler extends DefaultMessageSecurityExpressionHandler<Object> {

    private final WebSocketAuthenticatorService webSocketAuthenticatorService;
    private final BoardAccessUseCase boardAccessUseCase;

    @Autowired
    public AllowOwnIDMessageSecurityExpressionHandler(WebSocketAuthenticatorService webSocketAuthenticatorService, BoardAccessUseCase boardAccessUseCase) {
        this.webSocketAuthenticatorService = webSocketAuthenticatorService;
        this.boardAccessUseCase = boardAccessUseCase;
    }

    @Override
    protected SecurityExpressionOperations createSecurityExpressionRoot(
            Authentication authentication,
            Message<Object> invocation) {
        return new MessageSecurityExpressionRoot(authentication, invocation) {
            /**
             * Grants access if the user has the default user authority
             * and the requested destination starts with the given path followed by the user id + "/"
             * @param path the path prefix
             * @return whether access should be allowed
             */
            public boolean hasAuthorityUserAndIswOwn(String path) {
                Authentication auth = getAuthentication();
                return auth != null && auth.getAuthorities().contains(webSocketAuthenticatorService.defaultAuthority()) &&
                        ((String) Objects.requireNonNull(invocation.getHeaders().get("simpDestination")))
                                .startsWith(String.format("%s%s/", path, auth.getPrincipal()));
            }

            /**
             * Grants access if the user has the default user authority
             * and the user has access to the board with the id
             * @param path the path prefix
             * @return whether access should be allowed
             */
            public boolean hasAuthorityUserHasAccessToBoard(String path) {
                Authentication auth = getAuthentication();
                if (auth == null) return false;
                String requestPath = ((String) Objects.requireNonNull(invocation.getHeaders().get("simpDestination")));
                long boardId = Long.parseLong(requestPath.substring(path.length(), requestPath.indexOf("/", path.length())));
                boardAccessUseCase.validateAccess((Long) auth.getPrincipal(), boardId);
                return auth.getAuthorities().contains(webSocketAuthenticatorService.defaultAuthority());


            }
        };
    }
}
