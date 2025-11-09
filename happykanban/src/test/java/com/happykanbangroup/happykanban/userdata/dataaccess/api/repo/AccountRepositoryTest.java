package com.happykanbangroup.happykanban.userdata.dataaccess.api.repo;

import com.happykanbangroup.happykanban.BaseTest;
import com.happykanbangroup.happykanban.HappykanbanApplication;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class AccountRepositoryTest extends BaseTest {

    @Autowired
    private AccountRepository accountRepository;

    private Account acc1;


    @BeforeAll
    private void setUpAll(){
        acc1 = new Account("acc1@gmail.com","Alex","Count","abcdef","profilPic1");
        accountRepository.save(acc1);

    }

    @Test
    public void findAccountByEmail_Success(){
        String account_email = acc1.getEmail();
        Optional<Account> loadedAccount = accountRepository.findAccountByEmail(account_email);


        assertTrue(loadedAccount.isPresent());
        assertEquals(loadedAccount.get(), acc1);

    }
    @Test
    public void findAccountByEmail_Success_Empty(){
        String account_email = "acc3@gmail.com";
        Optional<Account> loadedAccount = accountRepository.findAccountByEmail(account_email);


        assertTrue(loadedAccount.isEmpty());

    }


    @AfterAll
    public void tearDownAll(){
        accountRepository.deleteAll();
    }

}
