package com.happykanbangroup.happykanban.carddata.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class CardDTO {

    private String title;
    private String description;
    private Integer priority;
    private Integer cost;
    private Long columnId;
    private Long cardId;
    private Long assignee;
    private Set<Long> labels;

}
