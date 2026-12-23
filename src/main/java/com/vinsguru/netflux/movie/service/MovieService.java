package com.vinsguru.netflux.movie.service;

import com.vinsguru.netflux.movie.dto.MovieDetails;
import com.vinsguru.netflux.movie.dto.MovieSearchRequest;
import com.vinsguru.netflux.movie.dto.MovieSummary;
import com.vinsguru.netflux.movie.entity.Movie;
import com.vinsguru.netflux.movie.exceptions.MovieNotFoundException;
import com.vinsguru.netflux.movie.mapper.MovieMapper;
import com.vinsguru.netflux.movie.repository.MovieRepository;
import com.vinsguru.netflux.movie.repository.MovieSpecifications;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private static final int DEFAULT_LIMIT = 20;
    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 100;
    private static final Sort SEARCH_SORT = Sort.by(
            Sort.Order.desc("voteCount").nullsLast(),
            Sort.Order.asc("id")
    );

    private final MovieRepository repository;

    public MovieService(MovieRepository repository) {
        this.repository = repository;
    }

    public MovieDetails getById(Long id) {
        return repository.findById(id)
                .map(MovieMapper::toDetails)
                .orElseThrow(() -> new MovieNotFoundException(id));
    }

    public List<MovieSummary> getByIds(List<Long> ids) {
        var moviesById = repository.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(Movie::getId, Function.identity()));
        return ids.stream()
                .distinct()
                .map(moviesById::get)
                .filter(Objects::nonNull)
                .map(MovieMapper::toSummary)
                .toList();
    }

    public List<MovieSummary> getPopular(Integer limit) {
        return repository.findByVoteCountIsNotNullOrderByVoteCountDescIdAsc(Limit.of(resolveLimit(limit)))
                .stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    public List<MovieSummary> getLatest(Integer limit) {
        return repository.findByReleaseDateLessThanEqualOrderByReleaseDateDescIdAsc(
                        LocalDate.now(),
                        Limit.of(resolveLimit(limit))
                )
                .stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    public List<MovieSummary> search(MovieSearchRequest request) {
        var spec = MovieSpecifications.titleContains(request.title())
                .and(MovieSpecifications.hasGenre(request.genre()));
        return repository.findBy(spec, query -> query.sortBy(SEARCH_SORT)
                        .limit(resolveLimit(request.limit()))
                        .all())
                .stream()
                .map(MovieMapper::toSummary)
                .toList();
    }

    private int resolveLimit(Integer limit) {
        return Objects.isNull(limit) ? DEFAULT_LIMIT : Math.clamp(limit, MIN_LIMIT, MAX_LIMIT);
    }

}
