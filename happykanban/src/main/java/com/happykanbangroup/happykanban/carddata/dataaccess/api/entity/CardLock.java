package com.happykanbangroup.happykanban.carddata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class CardLock extends AbstractEntity {

    @NotNull
    @OneToOne
    @JoinColumn(name = "card_id", unique = true)
    @OnDelete(action= OnDeleteAction.CASCADE)
    Card cardId;

    @NotNull
    String sessionId;

}
