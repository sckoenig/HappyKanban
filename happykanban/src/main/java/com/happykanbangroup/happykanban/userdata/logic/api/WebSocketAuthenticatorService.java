package com.happykanbangroup.happykanban.userdata.logic.api;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;

/**
 * Service to control whether a connection can be established with given username and password
 */
public interface WebSocketAuthenticatorService {
    /**
     * Checks whether there is a username password match in the database
     *
     * @param username the username / email of the user
     * @param password the password of the user
     * @return Token used by the server. This token currently cannot be used by the client to authenticate
     * @throws BadCredentialsException                    if the user is not allowed to connect with this username and password combination
     * @throws AuthenticationCredentialsNotFoundException if the username or password is null
     */
    UsernamePasswordAuthenticationToken getAuthenticatedOrFail(final String username, final String password) throws AuthenticationException;

    /**
     * @return the authority every authenticated user have
     */
    GrantedAuthority defaultAuthority();
}
