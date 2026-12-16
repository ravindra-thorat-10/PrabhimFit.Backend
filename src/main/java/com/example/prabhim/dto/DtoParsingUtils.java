package com.example.prabhim.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Shared deserialization helpers for tolerating real-world frontend JSON payloads
 * (blank strings, ISO datetimes, dd-MM-yyyy dates, mixed-case enums, and numeric/UUID strings).
 */
public final class DtoParsingUtils {

    private static final DateTimeFormatter DMY_DASH = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter DMY_SLASH = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter YMD_SPACE_HMS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DtoParsingUtils() {
    }

    public static LocalDate parseLocalDate(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof LocalDate ld) {
            return ld;
        }
        if (val instanceof LocalDateTime ldt) {
            return ldt.toLocalDate();
        }
        if (val instanceof List<?> list && list.size() >= 3) {
            Integer year = parseInteger(list.get(0));
            Integer month = parseInteger(list.get(1));
            Integer day = parseInteger(list.get(2));
            if (year != null && month != null && day != null) {
                try {
                    return LocalDate.of(year, month, day);
                } catch (Exception ignored) {
                    return null;
                }
            }
            return null;
        }
        if (val instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty() || "dd-mm-yyyy".equalsIgnoreCase(trimmed) || "null".equalsIgnoreCase(trimmed)) {
                return null;
            }
            if (trimmed.length() >= 10 && trimmed.substring(0, 10).matches("\\d{4}-\\d{2}-\\d{2}")) {
                try {
                    return LocalDate.parse(trimmed.substring(0, 10));
                } catch (Exception ignored) {
                    return null;
                }
            }
            for (DateTimeFormatter fmt : new DateTimeFormatter[] { DMY_DASH, DMY_SLASH }) {
                try {
                    return LocalDate.parse(trimmed, fmt);
                } catch (Exception ignored) {
                }
            }
            try {
                return LocalDate.parse(trimmed);
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    public static LocalDateTime parseLocalDateTime(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof LocalDateTime ldt) {
            return ldt;
        }
        if (val instanceof LocalDate ld) {
            return ld.atStartOfDay();
        }
        if (val instanceof List<?> list && list.size() >= 3) {
            Integer year = parseInteger(list.get(0));
            Integer month = parseInteger(list.get(1));
            Integer day = parseInteger(list.get(2));
            if (year != null && month != null && day != null) {
                int hour = list.size() > 3 && parseInteger(list.get(3)) != null ? parseInteger(list.get(3)) : 0;
                int min = list.size() > 4 && parseInteger(list.get(4)) != null ? parseInteger(list.get(4)) : 0;
                int sec = list.size() > 5 && parseInteger(list.get(5)) != null ? parseInteger(list.get(5)) : 0;
                try {
                    return LocalDateTime.of(year, month, day, hour, min, sec);
                } catch (Exception ignored) {
                    return null;
                }
            }
            return null;
        }
        if (val instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty() || "null".equalsIgnoreCase(trimmed)) {
                return null;
            }
            try {
                return LocalDateTime.parse(trimmed);
            } catch (Exception ignored) {
            }
            try {
                return OffsetDateTime.parse(trimmed).toLocalDateTime();
            } catch (Exception ignored) {
            }
            try {
                return LocalDateTime.parse(trimmed, YMD_SPACE_HMS);
            } catch (Exception ignored) {
            }
            LocalDate dateOnly = parseLocalDate(trimmed);
            return dateOnly != null ? dateOnly.atStartOfDay() : null;
        }
        return null;
    }

    public static UUID parseUuid(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof UUID u) {
            return u;
        }
        if (val instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return UUID.fromString(trimmed);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        if (val instanceof Map<?, ?> map) {
            Object idObj = map.get("id") != null ? map.get("id") : map.get("_id");
            return parseUuid(idObj);
        }
        return null;
    }

    public static <E extends Enum<E>> E parseEnum(Class<E> enumType, Object val) {
        if (val == null) {
            return null;
        }
        if (enumType.isInstance(val)) {
            return enumType.cast(val);
        }
        if (val instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            String normalized = trimmed.toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
            try {
                return Enum.valueOf(enumType, normalized);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    public static BigDecimal parseBigDecimal(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof BigDecimal bd) {
            return bd;
        }
        if (val instanceof Number) {
            try {
                return new BigDecimal(val.toString().trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        if (val instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(trimmed);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    public static Integer parseInteger(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Integer i) {
            return i;
        }
        if (val instanceof Number n) {
            return n.intValue();
        }
        if (val instanceof String s) {
            String trimmed = s.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return new BigDecimal(trimmed).intValue();
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    public static Boolean parseBoolean(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Boolean b) {
            return b;
        }
        if (val instanceof Number n) {
            return n.intValue() != 0;
        }
        if (val instanceof String s) {
            String trimmed = s.trim().toLowerCase(Locale.ROOT);
            if (trimmed.isEmpty()) {
                return null;
            }
            if ("true".equals(trimmed) || "1".equals(trimmed) || "yes".equals(trimmed)) {
                return Boolean.TRUE;
            }
            if ("false".equals(trimmed) || "0".equals(trimmed) || "no".equals(trimmed)) {
                return Boolean.FALSE;
            }
        }
        return null;
    }
}
