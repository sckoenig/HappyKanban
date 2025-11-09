package com.happykanbangroup.happykanban.carddata.dataaccess.api.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.Account;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Represents a card in a column.
 */
@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class Card extends AbstractEntity {

    @NotNull
    private String title;

    @javax.persistence.Column(length = 15000)
    private String description;

    @NotNull
    @JsonFormat(pattern="yyyy-MM-dd HH:mm") // TODO: use DTO instead
    private LocalDateTime created;

    @NotNull
    @JsonFormat(pattern="yyyy-MM-dd HH:mm") // TODO: use DTO instead
    private LocalDateTime updated;

    @NotNull
    @ColumnDefault(value = "0")
    private int priority;
    @NotNull
    @ColumnDefault(value = "0")
    private int cost;

    @ManyToOne
    @JsonIdentityReference(alwaysAsId = true) // TODO: use DTO instead
    private Account assignee;

    @ManyToOne
    @NotNull
    @JoinColumn(name = "column_id")
    @JsonIdentityReference(alwaysAsId = true) // TODO: use DTO instead
    @OnDelete(action= OnDeleteAction.CASCADE)
    private Column column;

    @ManyToMany(fetch = FetchType.EAGER)
    @JsonIdentityReference(alwaysAsId = true) // TODO: use DTO instead
    private Set<Label> assignedLabels;
}