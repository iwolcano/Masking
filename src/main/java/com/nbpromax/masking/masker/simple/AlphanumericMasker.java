package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.core.AbstractMasker;

import java.util.Random;

/**
 * 支持字母+数字的脱敏
 * - 字母映射到 A-Z
 * - 数字映射到 0-9
 * - 一致性脱敏（同样输入每次结果一致）
 * - 可选择保留字母/数字
 */
@MaskerType(
        value = "alphanumeric",
        aliases = {"alphaNum", "letterDigit"},
        description = "字母数字脱敏器，支持保留字母和/或数字的选择性脱敏"
)
public class AlphanumericMasker extends AbstractMasker {

    private final boolean keepLetters;
    private final boolean keepDigits;

    public AlphanumericMasker() {
        this(Configuration.newDefault());
    }

    public AlphanumericMasker(Configuration configuration) {
        super(configuration);
        this.keepLetters = configuration.getBool(MaskerConfKey.ALPHANUMERIC_KEEP_LETTERS, false);
        this.keepDigits = configuration.getBool(MaskerConfKey.ALPHANUMERIC_KEEP_DIGITS, false);
    }

    @Override
    public String mask(String original) {
        if (original == null || original.isEmpty()) return original;

        long seed = getSeed() ^ original.hashCode();
        Random random = new Random(seed);

        StringBuilder sb = new StringBuilder();
        for (char c : original.toCharArray()) {
            if (Character.isDigit(c)) {
                if (keepDigits) {
                    sb.append(c);
                } else {
                    sb.append(random.nextInt(10));
                }
            } else if (Character.isLetter(c)) {
                if (keepLetters) {
                    sb.append(c);
                } else {
                    sb.append((char) ('A' + random.nextInt(26)));
                }
            } else {
                sb.append(c); // 保留其他符号
            }
        }
        return sb.toString();
    }
}
