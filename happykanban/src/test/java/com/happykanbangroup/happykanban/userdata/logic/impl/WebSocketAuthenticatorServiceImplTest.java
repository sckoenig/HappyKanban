package com.happykanbangroup.happykanban.userdata.logic.impl;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.repo.AccountRepository;
import com.happykanbangroup.happykanban.userdata.logic.api.WebSocketAuthenticatorService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WebSocketAuthenticatorServiceImplTest extends BaseTest {

  @Autowired
  PasswordEncoder passwordEncoder;

  @Autowired
  AccountRepository accountRepository;

  @Autowired
  WebSocketAuthenticatorService webSocketAuthenticatorService;


  private Account registeredUser;
  private static final String RAW_PASSWORD = "Password1";

  @BeforeAll
  void setUpAll() {
    registeredUser = new Account("test@example.de",
            "", "", passwordEncoder.encode(RAW_PASSWORD), "filepath");
    accountRepository.save(registeredUser);
  }

  @AfterAll
  void tearDownAll() {
    accountRepository.deleteAll();
  }

  @Test
  void getAuthenticatedOrFail_failIfNull() {
    assertThrows(AuthenticationCredentialsNotFoundException.class, () ->
            webSocketAuthenticatorService.getAuthenticatedOrFail(null, "pw"));
    assertThrows(AuthenticationCredentialsNotFoundException.class, () ->
            webSocketAuthenticatorService.getAuthenticatedOrFail("test@example.de", null));
  }

  @Test
  void getAuthenticatedOrFail_wrongPair() {
    assertThrows(BadCredentialsException.class, () ->
            webSocketAuthenticatorService.getAuthenticatedOrFail(registeredUser.getEmail(), "pw"));
  }

  @Test
  void getAuthenticatedOrFail_hasUserRole() {
    UsernamePasswordAuthenticationToken token = webSocketAuthenticatorService
            .getAuthenticatedOrFail(registeredUser.getEmail(), RAW_PASSWORD);
    assertThat(token.getAuthorities()).contains(webSocketAuthenticatorService.defaultAuthority());
  }
}