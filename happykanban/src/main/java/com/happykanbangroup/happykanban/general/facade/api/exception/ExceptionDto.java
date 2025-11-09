package com.happykanbangroup.happykanban.general.facade.api.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A class to transfer an exception to the client
 */
@AllArgsConstructor
@Getter
@NoArgsConstructor
@Setter
public class ExceptionDto {
  String exceptionClass;
  String message;
}
