package com.happytails.springserver.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.sql.Date;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class RatingDTO {
    Date dateOfRate;
    Integer rating;
    String comment;
    @NotNull
    Long employeeId;
    @NotNull
    Long clientId;
}
