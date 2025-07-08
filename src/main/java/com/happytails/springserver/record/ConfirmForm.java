package com.happytails.springserver.record;

import lombok.Builder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Builder
public record ConfirmForm(String uuid,
                          @NotBlank(message = "Поле кода подтверждения не должно быть пустым")
                          @Pattern(message = "Код подтверждения должен состоять только из 6 цифр",
                                  regexp = "\\d{6}")
                          String code,
                          String cacheName) {
}
