package com.happytails.springserver.validation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class WrongConfirmCodeException extends Exception{
    String message;
}
