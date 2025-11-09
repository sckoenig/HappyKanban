package com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity;

import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.Color;
import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;

import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class Label extends AbstractEntity {

    @NotNull
    private String name;

    @NotNull
    @Embedded
    private Color color;

    @NotNull
    @ManyToOne
    @JsonIdentityReference(alwaysAsId = true) // TODO: use DTO instead
    private Board board;
    // Labels are part of a ManyToMany Relationship with cards. If a Board is deleted, labels can only
    // be deleted if all referencing cards are gone. -> no Cascading Delete here. Delete manually in deleteBoard

}
