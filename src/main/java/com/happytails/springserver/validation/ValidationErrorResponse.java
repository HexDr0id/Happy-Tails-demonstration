package com.happytails.springserver.validation;

import java.util.List;

public record ValidationErrorResponse(List<Violation> violations) {

}