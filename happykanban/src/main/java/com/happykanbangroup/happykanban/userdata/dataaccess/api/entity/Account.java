package com.happykanbangroup.happykanban.userdata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Represents a User of the application.
 */
@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class Account extends AbstractEntity {

    @NotNull
    @Email
    @Column(unique = true)
    private String email;

    private String surname;

    @NotNull
    private String name;

    @NotNull
    @Size(min = 6)
    private String password;

    @NotNull
    @NotBlank
    @Lob
    private String profilePicture;
}
