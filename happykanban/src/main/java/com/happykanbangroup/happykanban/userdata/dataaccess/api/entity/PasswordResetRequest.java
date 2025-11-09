package com.happykanbangroup.happykanban.userdata.dataaccess.api.entity;

import lombok.*;
import javax.persistence.Id;
import javax.validation.constraints.NotNull;
import javax.persistence.Entity;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class PasswordResetRequest {
    @Id
    @NotNull
    private String email;

    @NotNull
    private String verificationKey;
}
