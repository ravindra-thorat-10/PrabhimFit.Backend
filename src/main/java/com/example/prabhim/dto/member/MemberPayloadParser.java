package com.example.prabhim.dto.member;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.example.prabhim.dto.DtoParsingUtils;
import com.example.prabhim.entity.enums.Gender;
import com.example.prabhim.entity.enums.MemberStatus;

/**
 * Shared deserialization helpers so member DTOs accept real-world frontend payloads
 * (empty strings, mixed-case enums, ISO timestamps, dd-MM-yyyy dates, and flexible nested objects)
 * without triggering HttpMessageNotReadableException.
 */
final class MemberPayloadParser {

    private MemberPayloadParser() {
    }

    static LocalDate parseLocalDate(Object val) {
        return DtoParsingUtils.parseLocalDate(val);
    }

    static Gender parseGender(Object val) {
        if (val instanceof String s) {
            String upper = s.trim().toUpperCase(Locale.ROOT);
            if ("M".equals(upper)) {
                return Gender.MALE;
            }
            if ("F".equals(upper)) {
                return Gender.FEMALE;
            }
        }
        return DtoParsingUtils.parseEnum(Gender.class, val);
    }

    static MemberStatus parseMemberStatus(Object val) {
        return DtoParsingUtils.parseEnum(MemberStatus.class, val);
    }

    static UUID parseUuid(Object val) {
        return DtoParsingUtils.parseUuid(val);
    }

    static BigDecimal parseBigDecimal(Object val) {
        return DtoParsingUtils.parseBigDecimal(val);
    }

    static Integer parseInteger(Object val) {
        return DtoParsingUtils.parseInteger(val);
    }

    static Boolean parseBoolean(Object val) {
        return DtoParsingUtils.parseBoolean(val);
    }

    static void extractEmergencyContact(
            Object contact,
            Supplier<String> currentName,
            Consumer<String> setName,
            Supplier<String> currentPhone,
            Consumer<String> setPhone) {
        if (contact == null) {
            return;
        }
        if (contact instanceof Map<?, ?> map) {
            if (isBlank(currentName.get()) && map.get("name") != null) {
                String name = String.valueOf(map.get("name")).trim();
                if (!name.isEmpty()) {
                    setName.accept(name);
                }
            }
            if (isBlank(currentPhone.get()) && map.get("phone") != null) {
                String phone = String.valueOf(map.get("phone")).trim();
                if (!phone.isEmpty()) {
                    setPhone.accept(phone);
                }
            }
        } else if (contact instanceof String s) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) {
                if (trimmed.matches(".*\\d.*") && isBlank(currentPhone.get())) {
                    setPhone.accept(trimmed);
                } else if (isBlank(currentName.get())) {
                    setName.accept(trimmed);
                }
            }
        }
    }

    private static boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }
}
