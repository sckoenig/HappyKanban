package com.happykanbangroup.happykanban.userdata.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PasswordDTO {

    private Long accountID;
    private String oldPassword;
    private String newPassword;

}
