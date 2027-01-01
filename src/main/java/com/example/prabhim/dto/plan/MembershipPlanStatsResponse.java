package com.example.prabhim.dto.plan;

public class MembershipPlanStatsResponse {

    private long allPlansCount;
    private long membershipPlansCount;
    private long personalTrainingPlansCount;
    private long activePlansCount;
    private long inactivePlansCount;
    private long totalActiveSubscriptions;

    public MembershipPlanStatsResponse() {
    }

    public MembershipPlanStatsResponse(
            long allPlansCount,
            long membershipPlansCount,
            long personalTrainingPlansCount,
            long activePlansCount,
            long inactivePlansCount,
            long totalActiveSubscriptions) {
        this.allPlansCount = allPlansCount;
        this.membershipPlansCount = membershipPlansCount;
        this.personalTrainingPlansCount = personalTrainingPlansCount;
        this.activePlansCount = activePlansCount;
        this.inactivePlansCount = inactivePlansCount;
        this.totalActiveSubscriptions = totalActiveSubscriptions;
    }

    public long getAllPlansCount() {
        return allPlansCount;
    }

    public void setAllPlansCount(long allPlansCount) {
        this.allPlansCount = allPlansCount;
    }

    public long getMembershipPlansCount() {
        return membershipPlansCount;
    }

    public void setMembershipPlansCount(long membershipPlansCount) {
        this.membershipPlansCount = membershipPlansCount;
    }

    public long getPersonalTrainingPlansCount() {
        return personalTrainingPlansCount;
    }

    public void setPersonalTrainingPlansCount(long personalTrainingPlansCount) {
        this.personalTrainingPlansCount = personalTrainingPlansCount;
    }

    public long getActivePlansCount() {
        return activePlansCount;
    }

    public void setActivePlansCount(long activePlansCount) {
        this.activePlansCount = activePlansCount;
    }

    public long getInactivePlansCount() {
        return inactivePlansCount;
    }

    public void setInactivePlansCount(long inactivePlansCount) {
        this.inactivePlansCount = inactivePlansCount;
    }

    public long getTotalActiveSubscriptions() {
        return totalActiveSubscriptions;
    }

    public void setTotalActiveSubscriptions(long totalActiveSubscriptions) {
        this.totalActiveSubscriptions = totalActiveSubscriptions;
    }
}
