package com.example.prabhim.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.prabhim.dto.diet.DietProtocolCreateRequest;
import com.example.prabhim.dto.diet.DietProtocolResponse;
import com.example.prabhim.dto.diet.DietProtocolUpdateRequest;
import com.example.prabhim.dto.diet.DietStatsResponse;
import com.example.prabhim.entity.DietPlan;
import com.example.prabhim.entity.Member;
import com.example.prabhim.entity.Trainer;
import com.example.prabhim.entity.User;
import com.example.prabhim.exception.DietNotFoundException;
import com.example.prabhim.repository.DietPlanRepository;
import com.example.prabhim.repository.MemberRepository;
import com.example.prabhim.repository.TrainerRepository;
import com.example.prabhim.security.TenantContext;
import com.example.prabhim.service.DietPlanService;

import jakarta.persistence.criteria.Predicate;

@Service
@Transactional
public class DietPlanServiceImpl implements DietPlanService {

    private final DietPlanRepository dietPlanRepository;
    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final TenantContext tenantContext;

    public DietPlanServiceImpl(
            DietPlanRepository dietPlanRepository,
            MemberRepository memberRepository,
            TrainerRepository trainerRepository,
            TenantContext tenantContext
    ) {
        this.dietPlanRepository = dietPlanRepository;
        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
        this.tenantContext = tenantContext;
    }

    @Override
    public DietProtocolResponse createDietPlan(DietProtocolCreateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        DietPlan dietPlan = new DietPlan();
        dietPlan.setUser(currentUser);
        dietPlan.setPlanName(request.getName());
        dietPlan.setDailyCalories(request.getCalorieTarget());
        dietPlan.setDailyWaterTarget(request.getDailyWaterTarget());
        dietPlan.setBreakfastProtocol(request.getBreakfastProtocol());
        dietPlan.setLunchProtocol(request.getLunchProtocol());
        dietPlan.setDinnerProtocol(request.getDinnerProtocol());
        dietPlan.setSnacksProtocol(request.getSnacksProtocol());
        dietPlan.setSpecialGuidance(request.getSpecialGuidance());
        dietPlan.setProteinGrams(request.getProteinGrams());
        dietPlan.setCarbsGrams(request.getCarbsGrams());
        dietPlan.setFatGrams(request.getFatGrams());
        dietPlan.setMealSchedule(request.getMealSchedule());
        dietPlan.setStatus(request.getStatus() != null && !request.getStatus().trim().isEmpty()
                ? request.getStatus().trim().toUpperCase() : "ACTIVE");
        dietPlan.setStartDate(request.getStartDate());
        dietPlan.setEndDate(request.getEndDate());
        dietPlan.setNotes(request.getNotes());
        dietPlan.setGoal(request.getGoal());
        dietPlan.setPreference(request.getPreference());
        dietPlan.setSupplements(request.resolveSupplementsJson());
        dietPlan.setWeeklyMealPlan(request.resolveWeeklyMealPlanJson());

        // Ownership is always stamped from the authenticated JWT user (setUser above)

        // Associate Athlete / Member
        resolveAndSetMember(dietPlan, currentUser, request.resolveMemberId(), request.getMemberCode(), request.getAthleteName());

        // Associate Coach / Trainer
        resolveAndSetTrainer(dietPlan, currentUser, request.resolveTrainerId(), request.getCoachName());

        DietPlan saved = dietPlanRepository.save(dietPlan);
        return DietProtocolResponse.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DietProtocolResponse> getAllDietPlans(
            String search,
            UUID memberId,
            UUID trainerId,
            String status,
            Pageable pageable
    ) {
        User currentUser = tenantContext.requireCurrentUser();
        Specification<DietPlan> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Mandatory multi-tenant isolation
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
                Predicate planNameMatch = cb.like(cb.lower(root.get("planName")), searchPattern);
                Predicate athleteNameMatch = cb.like(cb.lower(root.get("athleteName")), searchPattern);
                Predicate coachNameMatch = cb.like(cb.lower(root.get("coachName")), searchPattern);
                Predicate guidanceMatch = cb.like(cb.lower(root.get("specialGuidance")), searchPattern);
                Predicate breakfastMatch = cb.like(cb.lower(root.get("breakfastProtocol")), searchPattern);
                Predicate lunchMatch = cb.like(cb.lower(root.get("lunchProtocol")), searchPattern);
                Predicate dinnerMatch = cb.like(cb.lower(root.get("dinnerProtocol")), searchPattern);
                Predicate snacksMatch = cb.like(cb.lower(root.get("snacksProtocol")), searchPattern);

                predicates.add(cb.or(
                        planNameMatch,
                        athleteNameMatch,
                        coachNameMatch,
                        guidanceMatch,
                        breakfastMatch,
                        lunchMatch,
                        dinnerMatch,
                        snacksMatch
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return dietPlanRepository.findAll(spec, pageable)
                .map(DietProtocolResponse::fromEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public DietProtocolResponse getDietPlanById(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        DietPlan dietPlan = findOwnedDietPlanOrThrow(id, currentUser);
        return DietProtocolResponse.fromEntity(dietPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DietProtocolResponse> getDietPlansByMemberId(UUID memberId) {
        User currentUser = tenantContext.requireCurrentUser();
        return dietPlanRepository.findByMemberIdOrderByCreatedAtDesc(memberId)
                .stream()
                .filter(d -> tenantContext.isOwnedBy(d.getUser(), d.getTenantId(), d.getCreatorEmail(), currentUser))
                .map(DietProtocolResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DietProtocolResponse getActiveDietPlanByMemberId(UUID memberId) {
        User currentUser = tenantContext.requireCurrentUser();
        DietPlan dietPlan = dietPlanRepository.findByMemberIdOrderByCreatedAtDesc(memberId)
                .stream()
                .filter(d -> "ACTIVE".equalsIgnoreCase(d.getStatus()))
                .filter(d -> tenantContext.isOwnedBy(d.getUser(), d.getTenantId(), d.getCreatorEmail(), currentUser))
                .findFirst()
                .orElseThrow(() -> new DietNotFoundException("No active diet protocol found for member id: " + memberId));
        return DietProtocolResponse.fromEntity(dietPlan);
    }

    @Override
    public DietProtocolResponse updateDietPlan(UUID id, DietProtocolUpdateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        DietPlan dietPlan = findOwnedDietPlanOrThrow(id, currentUser);

        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            dietPlan.setPlanName(request.getName().trim());
        }

        if (request.getCalorieTarget() != null) {
            dietPlan.setDailyCalories(request.getCalorieTarget());
        }

        if (request.getDailyWaterTarget() != null) {
            dietPlan.setDailyWaterTarget(request.getDailyWaterTarget());
        }

        if (request.getBreakfastProtocol() != null) {
            dietPlan.setBreakfastProtocol(request.getBreakfastProtocol());
        }

        if (request.getLunchProtocol() != null) {
            dietPlan.setLunchProtocol(request.getLunchProtocol());
        }

        if (request.getDinnerProtocol() != null) {
            dietPlan.setDinnerProtocol(request.getDinnerProtocol());
        }

        if (request.getSnacksProtocol() != null) {
            dietPlan.setSnacksProtocol(request.getSnacksProtocol());
        }

        if (request.getSpecialGuidance() != null) {
            dietPlan.setSpecialGuidance(request.getSpecialGuidance());
        }

        if (request.getProteinGrams() != null) {
            dietPlan.setProteinGrams(request.getProteinGrams());
        }

        if (request.getCarbsGrams() != null) {
            dietPlan.setCarbsGrams(request.getCarbsGrams());
        }

        if (request.getFatGrams() != null) {
            dietPlan.setFatGrams(request.getFatGrams());
        }

        if (request.getMealSchedule() != null) {
            dietPlan.setMealSchedule(request.getMealSchedule());
        }

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            dietPlan.setStatus(request.getStatus().trim().toUpperCase());
        }

        if (request.getStartDate() != null) {
            dietPlan.setStartDate(request.getStartDate());
        }

        if (request.getEndDate() != null) {
            dietPlan.setEndDate(request.getEndDate());
        }

        if (request.getNotes() != null) {
            dietPlan.setNotes(request.getNotes());
        }

        if (request.getGoal() != null) {
            dietPlan.setGoal(request.getGoal());
        }

        if (request.getPreference() != null) {
            dietPlan.setPreference(request.getPreference());
        }

        if (request.resolveSupplementsJson() != null) {
            dietPlan.setSupplements(request.resolveSupplementsJson());
        }

        if (request.resolveWeeklyMealPlanJson() != null) {
            dietPlan.setWeeklyMealPlan(request.resolveWeeklyMealPlanJson());
        }

        // Do not allow client payload to reassign tenant ownership

        // Update Athlete / Member if supplied
        if (request.getMemberId() != null || request.getMemberCode() != null || request.getAthleteName() != null) {
            resolveAndSetMember(dietPlan, currentUser, request.resolveMemberId(), request.getMemberCode(), request.getAthleteName());
        }

        // Update Coach / Trainer if supplied
        if (request.getTrainerId() != null || request.getCoachName() != null) {
            resolveAndSetTrainer(dietPlan, currentUser, request.resolveTrainerId(), request.getCoachName());
        }

        DietPlan saved = dietPlanRepository.save(dietPlan);
        return DietProtocolResponse.fromEntity(saved);
    }

    @Override
    public DietProtocolResponse updateDietPlanStatus(UUID id, String status) {
        User currentUser = tenantContext.requireCurrentUser();
        DietPlan dietPlan = findOwnedDietPlanOrThrow(id, currentUser);

        if (status != null && !status.trim().isEmpty()) {
            dietPlan.setStatus(status.trim().toUpperCase());
        }

        DietPlan saved = dietPlanRepository.save(dietPlan);
        return DietProtocolResponse.fromEntity(saved);
    }

    @Override
    public void deleteDietPlan(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        DietPlan dietPlan = findOwnedDietPlanOrThrow(id, currentUser);
        dietPlanRepository.delete(dietPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public DietStatsResponse getDietStats() {
        User currentUser = tenantContext.requireCurrentUser();
        UUID userId = currentUser.getId();
        String userEmail = TenantContext.normalizeEmail(currentUser);
        String emailKey = userEmail != null ? userEmail : "";
        String userIdStr = userId.toString().toLowerCase();

        long total = dietPlanRepository.countOwnedBy(userId, emailKey, userIdStr);
        long active = dietPlanRepository.countOwnedByStatus(userId, emailKey, userIdStr, "ACTIVE");
        long inactive = total - active;
        Double avgCalories = dietPlanRepository.findAverageCaloriesOwnedBy(userId, emailKey, userIdStr);
        Double avgWater = dietPlanRepository.findAverageWaterTargetOwnedBy(userId, emailKey, userIdStr);

        return new DietStatsResponse(
                total,
                active,
                inactive,
                avgCalories != null ? Math.round(avgCalories * 100.0) / 100.0 : 0.0,
                avgWater != null ? Math.round(avgWater * 10.0) / 10.0 : 0.0
        );
    }

    private DietPlan findOwnedDietPlanOrThrow(UUID id, User currentUser) {
        DietPlan dietPlan = dietPlanRepository.findById(id)
                .orElseThrow(() -> new DietNotFoundException("Diet protocol not found with id: " + id));
        tenantContext.verifyOwnership(dietPlan.getUser(), dietPlan.getTenantId(), dietPlan.getCreatorEmail(), currentUser, "diet protocol");
        return dietPlan;
    }

    private void resolveAndSetMember(DietPlan dietPlan, User currentUser, UUID memberId, String memberCode, String athleteName) {
        if (memberId != null) {
            Member member = memberRepository.findById(memberId)
                    .filter(m -> tenantContext.isOwnedBy(m.getUser(), m.getTenantId(), m.getCreatorEmail(), currentUser))
                    .orElse(null);
            if (member != null) {
                dietPlan.setMember(member);
                return;
            }
        }
        if (memberCode != null && !memberCode.trim().isEmpty()) {
            Member member = memberRepository.findFirstByUserIdAndMemberCodeIgnoreCase(currentUser.getId(), memberCode.trim()).orElse(null);
            if (member != null) {
                dietPlan.setMember(member);
                return;
            }
        }
        if (athleteName != null && !athleteName.trim().isEmpty()) {
            dietPlan.setAthleteName(athleteName.trim());
        }
    }

    private void resolveAndSetTrainer(DietPlan dietPlan, User currentUser, UUID trainerId, String coachName) {
        if (trainerId != null) {
            Trainer trainer = trainerRepository.findById(trainerId)
                    .filter(t -> tenantContext.isOwnedBy(t.getUser(), t.getTenantId(), t.getCreatorEmail(), currentUser))
                    .orElse(null);
            if (trainer != null) {
                dietPlan.setTrainer(trainer);
                return;
            }
        }
        if (coachName != null && !coachName.trim().isEmpty()) {
            dietPlan.setCoachName(coachName.trim());
            dietPlan.setAssignedBy(coachName.trim());
        }
    }
}
