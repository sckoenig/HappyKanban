package com.happykanbangroup.happykanban.userdata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Board;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType;
import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Set;

/**
 * Represents the individual preferences of an {@link Account} for a {@link Board}, linked via {@link BoardAccess} entity.
 */

@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BoardState extends AbstractEntity {

    @OneToOne
    @NotNull
    @OnDelete(action = OnDeleteAction.CASCADE)
    private BoardAccess boardAccess;

    @ManyToMany(fetch= FetchType.EAGER)
    private Set<Label> visibleLabelsFilter;
    @ManyToMany(fetch= FetchType.EAGER)
    private Set<Account> assigneeFilter;
    private String titleFilter;

    @NotNull
    private boolean unassignedFilterIsSet;

    @Enumerated(EnumType.STRING)
    private SortingType sortingType;
    @Enumerated(EnumType.STRING)
    private SortingDirection sortingDirection;

    @ManyToMany(fetch= FetchType.EAGER)
    private Set<Column> collapsedColumns;
}
