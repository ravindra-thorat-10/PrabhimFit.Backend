package com.example.prabhim.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.prabhim.dto.plan.MembershipPlanCreateRequest;
import com.example.prabhim.dto.plan.MembershipPlanResponse;
import com.example.prabhim.dto.plan.MembershipPlanStatsResponse;
import com.example.prabhim.dto.plan.MembershipPlanUpdateRequest;
import com.example.prabhim.entity.MembershipPlan;
import com.example.prabhim.entity.User;
import com.example.prabhim.entity.enums.MembershipStatus;
import com.example.prabhim.exception.PlanAlreadyExistsException;
import com.example.prabhim.exception.PlanNotFoundException;
import com.example.prabhim.repository.MembershipPlanRepository;
import com.example.prabhim.repository.MembershipRepository;
import com.example.prabhim.security.TenantContext;
import com.example.prabhim.service.MembershipPlanService;

@Service
@Transactional
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository membershipPlanRepository;
    private final MembershipRepository membershipRepository;
    private final TenantContext tenantContext;

    @Value("${app.seed-demo-data:false}")
    private boolean seedDemoData;

    public MembershipPlanServiceImpl(
            MembershipPlanRepository membershipPlanRepository,
            MembershipRepository membershipRepository,
            TenantContext tenantContext) {
        this.membershipPlanRepository = membershipPlanRepository;
        this.membershipRepository = membershipRepository;
        this.tenantContext = tenantContext;
    }

    @Override
    public void seedDefaultPlansIfEmpty() {
        if (!seedDemoData) {
            return;
        }
        User currentUser = tenantContext.getCurrentUser().orElse(null);
        if (currentUser == null) {
            return;
        }
        seedDefaultPlansForUser(currentUser);
    }

    private void seedDefaultPlansForUser(User currentUser) {
        if (!seedDemoData || currentUser == null) {
            return;
        }
        if (membershipPlanRepository.countByUserId(currentUser.getId()) == 0) {
            MembershipPlan basic = new MembershipPlan(
                    "Basic Fitness",
                    "Standard cardio and strength floor access with locker facility.",
                    new BigDecimal("1500.00"),
                    1,
                    "Full Gym Floor Access, Locker Room & Shower, Cardio Deck & Free Weights, Free WiFi Access",
                    "ACTIVE"
            );
            basic.setUser(currentUser);

            MembershipPlan standard = new MembershipPlan(
                    "Standard Pro",
                    "Most popular quarterly pass including fitness evaluation and nutrition consultation.",
                    new BigDecimal("4000.00"),
                    3,
                    "All Basic Features, Quarterly Body Assessment, Custom Diet Plan, Sauna & Steam Bath, 2 Guest Passes",
                    "ACTIVE"
            );
            standard.setUser(currentUser);

            MembershipPlan premium = new MembershipPlan(
                    "Premium Elite",
                    "Comprehensive 6-month wellness and athletic conditioning plan with dedicated trainer support.",
                    new BigDecimal("7000.00"),
                    6,
                    "All Standard Features, Dedicated Personal Trainer, Bi-weekly Diet Updates, Turnstile RFID Priority Access, Unlimited Sauna Access, 5 Guest Passes",
                    "ACTIVE"
            );
            premium.setUser(currentUser);

            MembershipPlan vip = new MembershipPlan(
                    "Annual VIP Athlete",
                    "365 days of uncompromised performance access, recovery suits, and elite personal mentoring.",
                    new BigDecimal("12000.00"),
                    12,
                    "All Premium Features, Full Year Gym Access, Personal Nutritionist & Coach, Recovery Lounge Access, FitCore Athlete Welcome Kit, Merchandise 20% Discount",
                    "ACTIVE"
            );
            vip.setUser(currentUser);

            membershipPlanRepository.saveAllAndFlush(List.of(basic, standard, premium, vip));
        }
    }

    @Override
    public List<MembershipPlanResponse> getAllPlans() {
        return getAllPlans(null, null, null);
    }

    @Override
    public List<MembershipPlanResponse> getAllPlans(String planType, String status, String search) {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultPlansForUser(currentUser);
        String normalizedType = normalizePlanTypeFilter(planType);
        List<MembershipPlan> plans = membershipPlanRepository.searchPlansByUserId(
                currentUser.getId(), normalizedType, status, search);
        return plans.stream()
                .map(p -> mapToResponse(p, currentUser.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public MembershipPlanStatsResponse getPlanStats() {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultPlansForUser(currentUser);
        UUID userId = currentUser.getId();

        long allCount = membershipPlanRepository.countByUserId(userId);
        long membershipCount = membershipPlanRepository.countByUserIdAndPlanType(userId, "MEMBERSHIP");
        long ptCount = membershipPlanRepository.countByUserIdAndPlanType(userId, "PERSONAL_TRAINING");
        long activeCount = membershipPlanRepository.countByUserIdAndStatusIgnoreCase(userId, "ACTIVE");
        long inactiveCount = membershipPlanRepository.countByUserIdAndStatusIgnoreCase(userId, "INACTIVE");

        long totalActiveSubs = 0;
        List<MembershipPlan> plans = membershipPlanRepository.findByUserIdOrderByPriceAsc(userId);
        for (MembershipPlan p : plans) {
            try {
                totalActiveSubs += membershipRepository.countByMemberUserIdAndPlanNameIgnoreCaseAndStatus(
                        userId, p.getName(), MembershipStatus.ACTIVE);
            } catch (Exception ignored) {
            }
        }

        return new MembershipPlanStatsResponse(
                allCount, membershipCount, ptCount, activeCount, inactiveCount, totalActiveSubs);
    }

    @Override
    public List<MembershipPlanResponse> getActivePlans() {
        User currentUser = tenantContext.requireCurrentUser();
        seedDefaultPlansForUser(currentUser);
        List<MembershipPlan> plans = membershipPlanRepository.findByUserIdAndStatusIgnoreCaseOrderByPriceAsc(
                currentUser.getId(), "ACTIVE");
        return plans.stream()
                .map(p -> mapToResponse(p, currentUser.getId()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPlanResponse getPlanById(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        MembershipPlan plan = findOwnedPlanOrThrow(id, currentUser);
        return mapToResponse(plan, currentUser.getId());
    }

    @Override
    public MembershipPlanResponse createPlan(MembershipPlanCreateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        String planName = request.resolveName();
        if (membershipPlanRepository.existsByUserIdAndNameIgnoreCase(currentUser.getId(), planName)) {
            throw new PlanAlreadyExistsException("Membership plan with name '" + planName + "' already exists");
        }

        MembershipPlan plan = new MembershipPlan();
        plan.setUser(currentUser);
        plan.setName(planName);
        plan.setDescription(request.resolveDescription());
        plan.setPrice(request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO);
        plan.setDurationMonths(request.getDurationMonths() != null ? request.getDurationMonths() : 1);
        plan.setPlanType(request.resolvePlanType());
        plan.setFeatures(request.resolveFeaturesString());
        plan.setStatus(request.getStatus() != null ? request.getStatus().toUpperCase() : "ACTIVE");

        MembershipPlan saved = membershipPlanRepository.save(plan);
        return mapToResponse(saved, currentUser.getId());
    }

    @Override
    public MembershipPlanResponse updatePlan(UUID id, MembershipPlanUpdateRequest request) {
        User currentUser = tenantContext.requireCurrentUser();
        MembershipPlan plan = findOwnedPlanOrThrow(id, currentUser);

        String newName = request.resolveName();
        if (newName != null && !newName.equalsIgnoreCase(plan.getName())) {
            if (membershipPlanRepository.existsByUserIdAndNameIgnoreCase(currentUser.getId(), newName)) {
                throw new PlanAlreadyExistsException("Membership plan with name '" + newName + "' already exists");
            }
            plan.setName(newName);
        }

        if (request.resolveDescription() != null) {
            plan.setDescription(request.resolveDescription());
        }

        if (request.getPrice() != null) {
            plan.setPrice(request.getPrice());
        }

        if (request.getDurationMonths() != null) {
            plan.setDurationMonths(request.getDurationMonths());
        }

        String updatedPlanType = request.resolvePlanType();
        if (updatedPlanType != null) {
            plan.setPlanType(updatedPlanType);
        }

        if (request.resolveFeaturesString() != null) {
            plan.setFeatures(request.resolveFeaturesString());
        }

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            plan.setStatus(request.getStatus().trim().toUpperCase());
        }

        MembershipPlan updated = membershipPlanRepository.save(plan);
        return mapToResponse(updated, currentUser.getId());
    }

    @Override
    public void deletePlan(UUID id) {
        User currentUser = tenantContext.requireCurrentUser();
        MembershipPlan plan = findOwnedPlanOrThrow(id, currentUser);
        long activeCount = 0;
        try {
            activeCount = membershipRepository.countByMemberUserIdAndPlanNameIgnoreCaseAndStatus(
                    currentUser.getId(), plan.getName(), MembershipStatus.ACTIVE);
        } catch (Exception ignored) {
        }
        if (activeCount > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete membership plan '" + plan.getName() + "' with " + activeCount
                            + " active subscriber(s). Mark it INACTIVE instead.");
        }
        membershipPlanRepository.delete(plan);
    }

    private String normalizePlanTypeFilter(String raw) {
        if (raw == null || raw.trim().isEmpty() || "ALL".equalsIgnoreCase(raw.trim())) {
            return null;
        }
        String norm = raw.trim().toUpperCase().replaceAll("[\\s-]+", "_");
        if ("PT".equals(norm) || "PERSONALTRAINING".equals(norm) || "PERSONAL_TRAINING".equals(norm)) {
            return "PERSONAL_TRAINING";
        }
        return norm;
    }

    private MembershipPlan findOwnedPlanOrThrow(UUID id, User currentUser) {
        MembershipPlan plan = membershipPlanRepository.findById(id)
                .orElseThrow(() -> new PlanNotFoundException("Membership plan not found with id: " + id));
        tenantContext.verifyOwnership(plan.getUser(), plan.getTenantId(), plan.getCreatorEmail(), currentUser, "membership plan");
        return plan;
    }

    private MembershipPlanResponse mapToResponse(MembershipPlan plan, UUID userId) {
        long activeCount = 0;
        try {
            activeCount = membershipRepository.countByMemberUserIdAndPlanNameIgnoreCaseAndStatus(
                    userId, plan.getName(), MembershipStatus.ACTIVE);
        } catch (Exception ignored) {
        }
        return MembershipPlanResponse.fromEntity(plan, activeCount);
    }
}
