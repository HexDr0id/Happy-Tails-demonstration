package com.happytails.springserver.record;

import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

public record LoginForm(
        @NotBlank(message = "Поле логина не должно быть пустым")
        String username,
        @Length(min = 8, message = "Длина пароля должна быть не менее 8 символов")
        String password) {
}
