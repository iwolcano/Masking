package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.core.AbstractMasker;

import java.util.Random;

/**
 * NumberMasker
 * - 一致性映射
 * - 整体 min/max 控制
 * - 可控输出长度
 * - 保留非数字字符
 */
@MaskerType(
        value = "number",
        aliases = {"num", "numeric"},
        description = "数字脱敏器，支持一致性映射、范围控制、长度控制和非数字字符保留"
)
public class NumberMasker extends AbstractMasker {

    public NumberMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    public String mask(String original) {
        if (original == null || original.isEmpty()) {
            throw new IllegalArgumentException("Original number is null or empty");
        }

        // 读取统一配置常量
        int outputLength = configuration.getInt(MaskerConfKey.NUMBER_OUTPUT_LENGTH, original.length());
        long min = configuration.getLong(MaskerConfKey.NUMBER_OUTPUT_MIN, 0);
        long max = configuration.getLong(MaskerConfKey.NUMBER_OUTPUT_MAX, (long) Math.pow(10, outputLength) - 1);

        if (min > max) {
            long tmp = min;
            min = max;
            max = tmp;
        }

        // 生成一致性脱敏值
        long seed = getSeed() ^ original.hashCode();
        Random random = new Random(seed);
        long range = max - min + 1;
        long maskedValue = min + (Math.abs(random.nextLong()) % range);

        // 格式化长度
        String maskedStr = String.valueOf(maskedValue);
        if (maskedStr.length() < outputLength) {
            maskedStr = String.format("%0" + outputLength + "d", maskedValue);
        } else if (maskedStr.length() > outputLength) {
            maskedStr = maskedStr.substring(0, outputLength);
        }

        // 保留非数字字符
        StringBuilder result = new StringBuilder();
        int digitIndex = 0;
        for (int i = 0; i < original.length(); i++) {
            char c = original.charAt(i);
            if (Character.isDigit(c)) {
                if (digitIndex < maskedStr.length()) {
                    result.append(maskedStr.charAt(digitIndex++));
                } else {
                    result.append('0');
                }
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }
}
