package com.happykanbangroup.happykanban.userdata.dto;

import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingDirection;
import com.happykanbangroup.happykanban.general.dataaccess.api.datatype.SortingType;
import com.happykanbangroup.happykanban.userdata.dataaccess.api.entity.BoardState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;
import java.util.Set;

/**
 * Data transfer object to send a {@link BoardState} to the frontend
 */

@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BoardStateDTO {
  @NotNull
  private Set<Long> visibleLabelsFilter;

  /**
   * List of all account-ids of the assignee the user filters to.
   * A null value means unassigned.
   */
  @NotNull
  private Set<Long> assigneeFilter;

  private String titleFilter;

  @Enumerated(EnumType.STRING)
  private SortingType sortingType;

  @Enumerated(EnumType.STRING)
  private SortingDirection sortingDirection;

  /**
   * The ids of the collapsed columns
   */
  @NotNull
  private Set<Long> collapsedColumns;
}
