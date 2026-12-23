package com.vinsguru.netflux.movie.repository;

import com.vinsguru.netflux.movie.entity.Movie;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;
import java.util.Objects;

public class MovieSpecifications {

    private static final char ESCAPE = '\\';

    public static Specification<Movie> titleContains(String title) {
        return (root, query, cb) ->
                Objects.isNull(title) ? cb.conjunction() :
                cb.like(cb.lower(root.get("title")), "%" + escape(title.toLowerCase(Locale.ROOT)) + "%", ESCAPE);
    }

    public static Specification<Movie> hasGenre(String genre) {
        return (root, query, cb) ->
                Objects.isNull(genre) ? cb.conjunction() :
                cb.greaterThan(cb.function("array_position", Integer.class, root.get("genres"), cb.literal(genre)), 0);
    }

    // LIKE wildcards in user input must match literally
    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

}
