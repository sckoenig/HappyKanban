package com.happykanbangroup.happykanban.boarddata.dto;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Column;
import lombok.*;

/**
 * DTO for the transport of {@link Column} Entities.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ColumnDTO {

    private Long boardId;
    private Long columnId;
    private String title;

}
