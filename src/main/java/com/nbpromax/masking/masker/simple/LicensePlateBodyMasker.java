package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.core.AbstractMasker;

import java.util.Random;

public class LicensePlateBodyMasker extends AbstractMasker {

    private static final char[] LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final char[] DIGITS = "0123456789".toCharArray();

    private final boolean keepLetters;
    private final boolean keepDigits;

    public LicensePlateBodyMasker(Configuration configuration) {
        super(configuration);
        // 从配置中获取是否保留字母和数字，默认都为 false
        this.keepLetters = configuration.getBool(MaskerConfKey.LICENSE_PLATE_BODY_KEEP_LETTERS, false);
        this.keepDigits = configuration.getBool(MaskerConfKey.LICENSE_PLATE_BODY_KEEP_DIGITS, false);
    }

    @Override
    public String mask(String original) {
        if (original == null || original.isEmpty()) return original;

        long seed = getSeed() ^ original.hashCode();
        Random random = new Random(seed);

        StringBuilder result = new StringBuilder(original.length());

        for (int i = 0; i < original.length(); i++) {
            char c = original.charAt(i);
            if (Character.isDigit(c)) {
                if (keepDigits) result.append(c);
                else result.append(DIGITS[random.nextInt(DIGITS.length)]);
            } else if (Character.isLetter(c)) {
                if (keepLetters) result.append(c);
                else result.append(LETTERS[random.nextInt(LETTERS.length)]);
            } else {
                result.append(c);
            }
        }

        return result.toString();
    }
}
