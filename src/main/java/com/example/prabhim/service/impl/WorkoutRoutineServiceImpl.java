package com.example.prabhim.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.prabhim.dto.workout.WorkoutExerciseRequest;
import com.example.prabhim.dto.workout.WorkoutRoutineCreateRequest;
import com.example.prabhim.dto.workout.WorkoutRoutineResponse;
import com.example.prabhim.dto.workout.WorkoutRoutineUpdateRequest;
import com.example.prabhim.dto.workout.WorkoutStatsResponse;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.Trainer;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.WorkoutExercise;
import com.example.prabhim.entity.WorkoutRoutine;
import com.example.prabhim.exception.WorkoutNotFoundException;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.repository.WorkoutExerciseRepository;
import com.example.prabhim.repository.WorkoutRoutineRepository;
import com.example.prabhim.security.TenantContext;
import com.example.prabhim.service.WorkoutRoutineService;

import jakarta.persistence.criteria.Predicate;

@Service
@Transactional
public class WorkoutRoutineServiceImpl implements WorkoutRoutineService {

    private final WorkoutRoutineRepository workoutRoutineRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final TenantContext tenantContext;

    public WorkoutRoutineServiceImpl(
            WorkoutRoutineRepository workoutRoutineRepository,
            WorkoutExerciseRepository workoutExerciseRepository,
            MemberRepository memberRepository,
            TrainerRepository trainerRepository,
            TenantContext tenantContext
    ) {
        this.workoutRoutineRepository = workoutRoutineRepository;
        this.workoutExerciseRepository = workoutExerciseRepository;
        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
        this.tenantContext = tenantContext;
    }

    @Override
    public WorkoutRoutineResponse createWorkoutRoutine(WorkoutRoutineCreateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        WorkoutRoutine routine = new WorkoutRoutine();
        routine.setUser(currentUser);
        routine.setName(request.getName());
        routine.setTrainingGoal(request.getTrainingGoal());
        routine.setDurationWeeks(request.getDurationWeeks());
        routine.setStatus(request.getStatus() != null ? request.getStatus().trim() : "ACTIVE");
        routine.setInstructions(request.getInstructions());

        if (request.resolveWeeklyScheduleJson() != null) {
            routine.setWeeklySchedule(request.resolveWeeklyScheduleJson());
        }

        // Associate Member / Athlete if provided
        UUID resolvedMemberId = request.resolveMemberId();
        if (resolvedMemberId != null) {
            Member member = memberRepository.findById(resolvedMemberId)
                    .filter(m -> tenantContext.isOwnedBy(m.getUser(), m.getTenantId(), m.getCreatorEmail(), currentUser))
                    .orElse(null);
            if (member != null) {
                routine.setMember(member);
            } else if (request.getAthleteName() != null) {
                routine.setAthleteName(request.getAthleteName().trim());
            }
        } else if (request.getMemberCode() != null && !request.getMemberCode().trim().isEmpty()) {
            Member member = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(currentUser.getId(), request.getMemberCode().trim()).orElse(null);
            if (member != null) {
                routine.setMember(member);
            } else if (request.getAthleteName() != null) {
                routine.setAthleteName(request.getAthleteName().trim());
            }
        } else if (request.getAthleteName() != null) {
            routine.setAthleteName(request.getAthleteName().trim());
        }

        // Associate Trainer / Coach if provided
        UUID resolvedTrainerId = request.resolveTrainerId();
        if (resolvedTrainerId != null) {
            Trainer trainer = trainerRepository.findById(resolvedTrainerId)
                    .filter(t -> tenantContext.isOwnedBy(t.getUser(), t.getTenantId(), t.getCreatorEmail(), currentUser))
                    .orElse(null);
            if (trainer != null) {
                routine.setTrainer(trainer);
            } else if (request.getCoachName() != null) {
                routine.setCoachName(request.getCoachName().trim());
            }
        } else if (request.getCoachName() != null) {
            routine.setCoachName(request.getCoachName().trim());
        }

        // Add Prescribed Exercises Roster
        if (request.getExercises() != null && !request.getExercises().isEmpty()) {
            int order = 1;
            for (WorkoutExerciseRequest exReq : request.getExercises()) {
                WorkoutExercise exercise = new WorkoutExercise();
                exercise.setExerciseName(exReq.getExerciseName());
                exercise.setSets(exReq.getSets() != null ? exReq.getSets() : 1);
                exercise.setReps(exReq.getReps() != null && !exReq.getReps().trim().isEmpty() ? exReq.getReps().trim() : "10-12");
                exercise.setTargetWeight(exReq.getTargetWeight());
                exercise.setRestInterval(exReq.getRestInterval());
                exercise.setOrderIndex(exReq.getOrderIndex() != null ? exReq.getOrderIndex() : order++);
                exercise.setNotes(exReq.getNotes());
                routine.addExercise(exercise);
            }
        }

        WorkoutRoutine saved = workoutRoutineRepository.save(routine);
        return WorkoutRoutineResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkoutRoutineResponse> getAllWorkoutRoutines(
            String search, UUID memberId, UUID trainerId, String status, Pageable pageable
    ) {
        return getAllWorkoutRoutines(search, memberId, trainerId, status, null, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkoutRoutineResponse> getAllWorkoutRoutines(
            String search, UUID memberId, UUID trainerId, String status, String creatorEmail, Pageable pageable
    ) {
        User currentUser = tenantContext.requireCurrentUser();
        Specification<WorkoutRoutine> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always isolate strictly by the authenticated JWT account (ignore client-supplied creatorEmail/tenantId)
            predicates.add(TenantContext.tenantPredicate(cb, root, currentUser));

            if (memberId != null) {
                predicates.add(cb.equal(root.get("member").get("id"), memberId));
            }

            if (trainerId != null) {
                predicates.add(cb.equal(root.get("trainer").get("id"), trainerId));
            }

            if (status != null && !status.trim().isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("status")), status.trim().toLowerCase()));
            }

            if (search != null && !search.trim().isEmpty()) {
                String searchPattern = "%" + search.trim().toLowerCase() + "%";
                Predicate nameMatch = cb.like(cb.lower(root.get("name")), searchPattern);
                Predicate goalMatch = cb.like(cb.lower(root.get("trainingGoal")), searchPattern);
                Predicate athleteMatch = cb.like(cb.lower(root.get("athleteName")), searchPattern);
                Predicate coachMatch = cb.like(cb.lower(root.get("coachName")), searchPattern);
                predicates.add(cb.or(nameMatch, goalMatch, athleteMatch, coachMatch));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return workoutRoutineRepository.findAll(spec, pageable)
                .map(WorkoutRoutineResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutRoutineResponse getWorkoutRoutineById(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        WorkoutRoutine routine = findOwnedRoutineOrThrow(id, currentUser);
        return WorkoutRoutineResponse.fromEntity(routine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutRoutineResponse> getWorkoutRoutinesByMemberId(UUID memberId) {
        User currentUser = tenantContext.requireCurrentUser();
        return workoutRoutineRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                .filter(r -> tenantContext.isOwnedBy(r.getUser(), r.getTenantId(), r.getCreatorEmail(), currentUser))
                .map(WorkoutRoutineResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutRoutineResponse getActiveWorkoutRoutineByMemberId(UUID memberId) {
        User currentUser = tenantContext.requireCurrentUser();
        return workoutRoutineRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
                .filter(r -> "ACTIVE".equalsIgnoreCase(r.getStatus()))
                .filter(r -> tenantContext.isOwnedBy(r.getUser(), r.getTenantId(), r.getCreatorEmail(), currentUser))
                .findFirst()
                .map(WorkoutRoutineResponse::fromEntity)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutStatsResponse getWorkoutStats() {
        User currentUser = tenantContext.requireCurrentUser();
        UUID userId = currentUser.getId();
        String userEmail = TenantContext.normalizeEmail(currentUser);
        String emailKey = userEmail != null ? userEmail : "";
        String userIdStr = userId.toString().toLowerCase();

        long totalRoutines = workoutRoutineRepository.countOwnedBy(userId, emailKey, userIdStr);
        long activeRoutines = workoutRoutineRepository.countOwnedByStatus(userId, emailKey, userIdStr, "ACTIVE");
        long totalExercises = workoutExerciseRepository.countOwnedBy(userId, emailKey, userIdStr);
        long totalAthletes = memberRepository.countByUserId(userId);
        return new WorkoutStatsResponse(totalRoutines, activeRoutines, totalExercises, totalAthletes);
    }

    @Override
    public WorkoutRoutineResponse updateWorkoutRoutine(UUID id, WorkoutRoutineUpdateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        WorkoutRoutine routine = findOwnedRoutineOrThrow(id, currentUser);

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            routine.setName(request.getName().trim());
        }

        if (request.getTrainingGoal() != null) {
            routine.setTrainingGoal(request.getTrainingGoal().trim());
        }

        if (request.getDurationWeeks() != null) {
            routine.setDurationWeeks(request.getDurationWeeks());
        }

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            routine.setStatus(request.getStatus().trim());
        }

        if (request.getInstructions() != null) {
            routine.setInstructions(request.getInstructions().trim());
        }

        if (request.resolveWeeklyScheduleJson() != null) {
            routine.setWeeklySchedule(request.resolveWeeklyScheduleJson());
        }

        // Do not allow client payload to reassign tenant ownership

        // Update Member / Athlete if provided
        UUID resolvedMemberId = request.resolveMemberId();
        if (resolvedMemberId != null) {
            Member member = memberRepository.findById(resolvedMemberId)
                    .filter(m -> tenantContext.isOwnedBy(m.getUser(), m.getTenantId(), m.getCreatorEmail(), currentUser))
                    .orElse(null);
            if (member != null) {
                routine.setMember(member);
            }
        } else if (request.getMemberCode() != null && !request.getMemberCode().trim().isEmpty()) {
            Member member = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(currentUser.getId(), request.getMemberCode().trim()).orElse(null);
            if (member != null) {
                routine.setMember(member);
            }
        }
        if (request.getAthleteName() != null) {
            routine.setAthleteName(request.getAthleteName().trim());
        }

        // Update Trainer / Coach if provided
        UUID resolvedTrainerId = request.resolveTrainerId();
        if (resolvedTrainerId != null) {
            Trainer trainer = trainerRepository.findById(resolvedTrainerId)
                    .filter(t -> tenantContext.isOwnedBy(t.getUser(), t.getTenantId(), t.getCreatorEmail(), currentUser))
                    .orElse(null);
            if (trainer != null) {
                routine.setTrainer(trainer);
            }
        }
        if (request.getCoachName() != null) {
            routine.setCoachName(request.getCoachName().trim());
        }

        // Update Exercises roster if provided
        if (request.getExercises() != null) {
            routine.clearExercises();
            int order = 1;
            for (WorkoutExerciseRequest exReq : request.getExercises()) {
                WorkoutExercise exercise = new WorkoutExercise();
                exercise.setExerciseName(exReq.getExerciseName());
                exercise.setSets(exReq.getSets() != null ? exReq.getSets() : 1);
                exercise.setReps(exReq.getReps() != null && !exReq.getReps().trim().isEmpty() ? exReq.getReps().trim() : "10-12");
                exercise.setTargetWeight(exReq.getTargetWeight());
                exercise.setRestInterval(exReq.getRestInterval());
                exercise.setOrderIndex(exReq.getOrderIndex() != null ? exReq.getOrderIndex() : order++);
                exercise.setNotes(exReq.getNotes());
                routine.addExercise(exercise);
            }
        }

        WorkoutRoutine saved = workoutRoutineRepository.save(routine);
        return WorkoutRoutineResponse.fromEntity(saved);
    }

    @Override
    public void deleteWorkoutRoutine(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        WorkoutRoutine routine = findOwnedRoutineOrThrow(id, currentUser);
        workoutRoutineRepository.delete(routine);
    }

    @Override
    public WorkoutRoutineResponse addExercise(UUID routineId, WorkoutExerciseRequest exerciseRequest) {
        User currentUser = tenantContext.requireCurrentUser();
        WorkoutRoutine routine = findOwnedRoutineOrThrow(routineId, currentUser);

        WorkoutExercise exercise = new WorkoutExercise();
        exercise.setExerciseName(exerciseRequest.getExerciseName());
        exercise.setSets(exerciseRequest.getSets() != null ? exerciseRequest.getSets() : 1);
        exercise.setReps(exerciseRequest.getReps() != null && !exerciseRequest.getReps().trim().isEmpty() ? exerciseRequest.getReps().trim() : "10-12");
        exercise.setTargetWeight(exerciseRequest.getTargetWeight());
        exercise.setRestInterval(exerciseRequest.getRestInterval());
        exercise.setOrderIndex(exerciseRequest.getOrderIndex() != null ? exerciseRequest.getOrderIndex() : routine.getExercises().size() + 1);
        exercise.setNotes(exerciseRequest.getNotes());

        routine.addExercise(exercise);
        WorkoutRoutine saved = workoutRoutineRepository.save(routine);
        return WorkoutRoutineResponse.fromEntity(saved);
    }

    @Override
    public WorkoutRoutineResponse removeExercise(UUID routineId, UUID exerciseId) {
        User currentUser = tenantContext.requireCurrentUser();
        WorkoutRoutine routine = findOwnedRoutineOrThrow(routineId, currentUser);

        WorkoutExercise target = routine.getExercises().stream()
                .filter(e -> e.getId() != null && e.getId().equals(exerciseId))
                .findFirst()
                .orElse(null);

        if (target != null) {
            routine.removeExercise(target);
            workoutRoutineRepository.save(routine);
        }

        return WorkoutRoutineResponse.fromEntity(routine);
    }

    private WorkoutRoutine findOwnedRoutineOrThrow(UUID id, User currentUser) {
        WorkoutRoutine routine = workoutRoutineRepository.findById(id)
                .orElseThrow(() -> new WorkoutNotFoundException("Workout routine not found with id: " + id));
        tenantContext.verifyOwnership(routine.getUser(), routine.getTenantId(), routine.getCreatorEmail(), currentUser, "workout routine");
        return routine;
    }
}
