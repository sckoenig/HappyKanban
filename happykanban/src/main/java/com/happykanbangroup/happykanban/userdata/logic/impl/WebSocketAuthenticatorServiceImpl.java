package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.WebSocketAuthenticatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class WebSocketAuthenticatorServiceImpl implements WebSocketAuthenticatorService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public WebSocketAuthenticatorServiceImpl(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UsernamePasswordAuthenticationToken getAuthenticatedOrFail(String email, String password) throws AuthenticationException {
        if (email == null || email.trim().isEmpty()) {
            throw new AuthenticationCredentialsNotFoundException("Email was null or empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new AuthenticationCredentialsNotFoundException("Password was null or empty.");
        }

        Account account = credentialsCheck(email, password);
        if (account == null) {
            throw new BadCredentialsException("Bad credentials for user " + email);
        }

        // null credentials, we do not pass the password along
        return new UsernamePasswordAuthenticationToken(
                account.getId(),
                null,
                Collections.singleton(defaultAuthority()) // MUST provide at least one role
        );
    }

    private Account credentialsCheck(String email, String password) {
        Optional<Account> account = accountRepository.findAccountByEmail(email);
        if (account.isEmpty()) {
            return null;
        }

        if (passwordEncoder.matches(password, account.get().getPassword())) {
            return account.get();
        } else {
            return null;
        }
    }

    public GrantedAuthority defaultAuthority() {
        return () -> "USER";
    }
}
