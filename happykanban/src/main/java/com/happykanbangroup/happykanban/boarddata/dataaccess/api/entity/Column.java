package com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

/**
 * Represents a column of a board.
 */
@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@Table(name = "ColumnEntity") // table renamed as "column" is reserved in sql
public class Column extends AbstractEntity {

    @NotNull
    private String title;

    @NotNull
    private int position;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "board_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Board board;

}