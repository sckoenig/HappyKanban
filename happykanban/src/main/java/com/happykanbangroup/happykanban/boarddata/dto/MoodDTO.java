package com.happykanbangroup.happykanban.boarddata.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class MoodDTO {
    private Integer voting;
    private String comment;
    private long boardId;
}
