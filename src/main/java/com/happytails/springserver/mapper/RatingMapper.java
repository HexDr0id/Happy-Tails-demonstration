package com.happytails.springserver.mapper;

import com.happytails.springserver.dto.RatingDTO;
import com.happytails.springserver.models.Rating;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RatingMapper {


    Rating dtoToRating(RatingDTO ratingDTO);

    RatingDTO ratingToDto(Rating rating);
}
