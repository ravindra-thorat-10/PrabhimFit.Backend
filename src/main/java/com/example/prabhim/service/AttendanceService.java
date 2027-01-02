package com.example.prabhim.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.prabhim.dto.attendance.AttendanceCheckOutRequest;
import com.example.prabhim.dto.attendance.AttendanceMarkRequest;
import com.example.prabhim.dto.attendance.AttendanceResponse;
import com.example.prabhim.dto.attendance.AttendanceStatsResponse;

public interface AttendanceService {

    Page<AttendanceResponse> getAttendance(String search, LocalDate date, String status, Pageable pageable);

    default Page<AttendanceResponse> getAttendance(
            String search,
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            String status,
            String role,
            Boolean isTrainerAttendance,
            UUID memberId,
            UUID trainerId,
            Pageable pageable) {
        return getAttendance(search, date, status, pageable);
    }

    AttendanceResponse getAttendanceById(UUID id);

    AttendanceStatsResponse getAttendanceStats(LocalDate date);

    default AttendanceStatsResponse getAttendanceStats(
            LocalDate date,
            LocalDate startDate,
            LocalDate endDate,
            String role) {
        return getAttendanceStats(date);
    }

    AttendanceResponse markAttendance(AttendanceMarkRequest request);

    AttendanceResponse updateAttendance(UUID id, AttendanceMarkRequest request);

    AttendanceResponse checkOut(UUID id, AttendanceCheckOutRequest request);

    void deleteAttendance(UUID id);

    byte[] exportAttendanceCsv(LocalDate date);

    void seedDefaultAttendanceIfEmpty();
}
