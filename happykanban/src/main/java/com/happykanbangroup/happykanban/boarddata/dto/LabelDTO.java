package com.happykanbangroup.happykanban.boarddata.dto;

import com.happykanbangroup.happykanban.boarddata.dataaccess.api.entity.Label;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO for the transport of {@link Label} Entities.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter

public class LabelDTO {

    private Long labelId;
    private String name;
    private String color;
    private Long boardId;

}
