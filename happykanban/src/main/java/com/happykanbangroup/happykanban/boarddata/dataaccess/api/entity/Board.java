package com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity;

import com.happykanbangroup.happykanban.general.dataaccess.api.entity.AbstractEntity;
import lombok.*;

import javax.persistence.Entity;
import javax.validation.constraints.NotNull;

/**
 * Represents a kanban board.
 */
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
public class Board extends AbstractEntity {

  @NotNull
  private String title;

}
