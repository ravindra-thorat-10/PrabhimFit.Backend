package com.example.prabhim.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.prabhim.entity.WorkoutExercise;

@Repository
public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, UUID> {

    List<WorkoutExercise> findByWorkoutRoutineIdOrderByOrderIndexAsc(UUID workoutRoutineId);

    @Query("SELECT COUNT(e) FROM WorkoutExercise e WHERE e.workoutRoutine.user.id = :userId OR (e.workoutRoutine.user IS NULL AND (LOWER(COALESCE(e.workoutRoutine.tenantId, '')) IN (:email, :userIdStr) OR LOWER(COALESCE(e.workoutRoutine.creatorEmail, '')) IN (:email, :userIdStr)))")
    long countOwnedBy(@Param("userId") UUID userId, @Param("email") String email, @Param("userIdStr") String userIdStr);

    void deleteByWorkoutRoutineId(UUID workoutRoutineId);
}
