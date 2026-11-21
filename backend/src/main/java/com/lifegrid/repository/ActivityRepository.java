package com.lifegrid.repository;

import com.lifegrid.model.Activity;
import com.lifegrid.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByUserAndActiveTrue(User user);
    List<Activity> findByUser(User user);
    List<Activity> findByActiveTrue();
    Optional<Activity> findByIdAndUser(Long id, User user);
}
