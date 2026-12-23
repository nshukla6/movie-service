package com.vinsguru.netflux.movie.repository;

import com.vinsguru.netflux.movie.entity.Movie;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {

    List<Movie> findByVoteCountIsNotNullOrderByVoteCountDescIdAsc(Limit limit);

    // the <= comparison also excludes null release dates
    List<Movie> findByReleaseDateLessThanEqualOrderByReleaseDateDescIdAsc(LocalDate date, Limit limit);

}
