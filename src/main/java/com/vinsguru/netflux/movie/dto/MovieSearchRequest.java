package com.vinsguru.netflux.movie.dto;

import jakarta.validation.constraints.AssertTrue;
import org.springframework.util.StringUtils;

import java.util.Objects;

public record MovieSearchRequest(String title,
                                 String genre,
                                 Integer limit) {

    // blank parameters are treated as not provided
    public MovieSearchRequest {
        title = StringUtils.hasText(title) ? title : null;
        genre = StringUtils.hasText(genre) ? genre : null;
    }

    @AssertTrue(message = "At least one of title or genre is required")
    public boolean isAtLeastOnePresent() {
        return Objects.nonNull(title) || Objects.nonNull(genre);
    }

}
