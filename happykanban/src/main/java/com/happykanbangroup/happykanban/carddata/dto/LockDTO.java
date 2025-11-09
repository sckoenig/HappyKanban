package com.happykanbangroup.happykanban.carddata.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO for Lock transfer.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class LockDTO {

    Long cardID;
    boolean successful;

}
