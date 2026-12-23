package com.votesphere.repository;

import com.votesphere.entity.Election;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ElectionRepository extends JpaRepository<Election, Long> {
    List<Election> findAllByOrderByIdDesc();
    List<Election> findByStatusOrderByIdDesc(Election.Status status);

    /** Shared lock: many voters may vote together, but the election cannot change meanwhile. */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select e from Election e where e.id = :id")
    Optional<Election> findForVoting(@Param("id") Long id);

    /** Exclusive lock: used when changing an election or its candidates. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Election e where e.id = :id")
    Optional<Election> findForUpdate(@Param("id") Long id);
}
