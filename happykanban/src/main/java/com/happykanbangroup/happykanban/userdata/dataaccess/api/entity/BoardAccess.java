package com.happykanbangroup.happykanban.userdata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Role;
import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Represents the access privilege of an {@link Account} to a {@link Board}.
 */
@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class BoardAccess extends AbstractEntity {

    @NotNull
    @ManyToOne
    @JoinColumn(name = "user_id")
    //@OnDelete(action= OnDeleteAction.CASCADE)
    private Account user;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "board_id")
    @OnDelete(action= OnDeleteAction.CASCADE)
    private Board board;

    @NotNull
    @Enumerated(EnumType.STRING)
    @ColumnDefault(value = "'ADMIN'")
    @Column(length = 32, columnDefinition = "varchar(32) default 'ADMIN'")
    private Role role;

    //this should be null when boardAccess is first created, so user can vote on first day
    private LocalDate lastMoodSubmit;

}
