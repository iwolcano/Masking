package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.AbstractMasker;

import java.util.Random;

/**
 * 证件号码
 * - 去掉 I 和 O 避免混淆
 * - 一致性脱敏
 */
public class CertificateLetterMasker extends AbstractMasker {

    // 允许的字母集合（去掉 I 和 O）
    private static final char[] LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();

    public CertificateLetterMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    public String mask(String letter) {
        if (letter == null || letter.isEmpty()) return letter;

        // 一致性种子
        long seed = getSeed() ^ letter.hashCode();
        Random random = new Random(seed);

        // 从允许字母中随机选择
        char masked = LETTERS[random.nextInt(LETTERS.length)];
        return String.valueOf(masked);
    }
}
