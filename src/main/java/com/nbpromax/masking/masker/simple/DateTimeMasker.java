package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.core.AbstractMasker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * DateTimeMasker
 * - 自动识别常见日期和时间格式，包括纯日期
 * - 支持固定偏移天数/秒数
 * - 输出格式保持原始格式
 * - 精度控制（YEAR, MONTH, DAY, HOUR, MINUTE, SECOND）
 */
@MaskerType(
        value = "datetime",
        description = "日期时间脱敏器，支持常见日期时间格式识别、固定偏移、精度控制等功能"
)
public class DateTimeMasker extends AbstractMasker {

    private static final List<String> COMMON_PATTERNS = Arrays.asList(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss",
            "yyyyMMddHHmmss",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd",
            "yyyyMMdd"
    );
    private static final String DEFAULT_DATETIME = "2025-11-05 00:00:00";
    private String lastDetectedFormat = "yyyy-MM-dd HH:mm:ss";

    public DateTimeMasker() {
        this(Configuration.newDefault());
    }

    public DateTimeMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    public String mask(String rawValue) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return configuration.getString(MaskerConfKey.DATETIME_DEFAULT, DEFAULT_DATETIME);
        }

        String inputFormat = configuration.getString(MaskerConfKey.DATETIME_FORMAT_IN, null);
        LocalDateTime dt = tryParseDateTime(rawValue, inputFormat);
        if (dt == null) {
            return configuration.getString(MaskerConfKey.DATETIME_DEFAULT, DEFAULT_DATETIME);
        }

        // 固定偏移
        int offsetDays = configuration.getInt(MaskerConfKey.DATETIME_OFFSET_DAYS, 0);
        int offsetSeconds = configuration.getInt(MaskerConfKey.DATETIME_OFFSET_SECONDS, 0);

        // 使用 seed 控制随机微调
        long seed = getSeed() ^ rawValue.hashCode();
        Random random = new Random(seed);

        // 如果固定偏移为0，可增加小幅随机微调
        if (offsetDays == 0) {
            offsetDays += random.nextInt(3) - 1; // -1,0,1
        }
        if (offsetSeconds == 0) {
            offsetSeconds += random.nextInt(7201) - 3600; // -3600~+3600秒
        }

        dt = dt.plusDays(offsetDays).plusSeconds(offsetSeconds);

        // 精度控制
        String precision = configuration.getString(MaskerConfKey.DATETIME_PRECISION, "SECOND").toUpperCase();
        switch (precision) {
            case "YEAR":
                dt = dt.withDayOfYear(1).withHour(0).withMinute(0).withSecond(0);
                break;
            case "MONTH":
                dt = dt.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
                break;
            case "DAY":
                dt = dt.withHour(0).withMinute(0).withSecond(0);
                break;
            case "HOUR":
                dt = dt.withMinute(0).withSecond(0);
                break;
            case "MINUTE":
                dt = dt.withSecond(0);
                break;
        }

        String outputFormat = configuration.getString(MaskerConfKey.DATETIME_FORMAT_OUT, lastDetectedFormat);
        return dt.format(DateTimeFormatter.ofPattern(outputFormat));
    }

    private LocalDateTime tryParseDateTime(String value, String forcedFormat) {
        if (forcedFormat != null) {
            try {
                lastDetectedFormat = forcedFormat;
                return parseToDateTime(value, forcedFormat);
            } catch (DateTimeParseException ignored) {
            }
        }

        for (String pattern : COMMON_PATTERNS) {
            try {
                lastDetectedFormat = pattern;
                return parseToDateTime(value, pattern);
            } catch (DateTimeParseException ignored) {
            }
        }

        return null;
    }

    private LocalDateTime parseToDateTime(String value, String pattern) {
        // 判断格式中是否有时间部分
        if (pattern.contains("H") || pattern.contains("m") || pattern.contains("s")) {
            return LocalDateTime.parse(value, DateTimeFormatter.ofPattern(pattern));
        } else {
            LocalDate date = LocalDate.parse(value, DateTimeFormatter.ofPattern(pattern));
            return date.atStartOfDay();
        }
    }
}
