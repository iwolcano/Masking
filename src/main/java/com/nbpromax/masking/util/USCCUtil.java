package com.nbpromax.masking.util;

public class USCCUtil {

    // 基础字符集 (共 31 个字符)
    private static final char[] BASE_CODE_ARRAY = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
            'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'J', 'K',
            'L', 'M', 'N', 'P', 'Q', 'R', 'T', 'U', 'W', 'X', 'Y'
    };

    // 权重因子，共 17 位
    private static final int[] WEIGHTS = {
            1, 3, 9, 27, 19, 26, 16, 17, 20,
            29, 25, 13, 8, 24, 10, 30, 28
    };

    /**
     * 用于将字符转为对应值，比如：
     * '0'->0, 'A'->10, 'B'->11, ... 'Y'->30
     */
    private static int charToValue(char c) {
        if (c >= '0' && c <= '9') return c - '0';

        switch (c) {
            case 'A':
                return 10;
            case 'B':
                return 11;
            case 'C':
                return 12;
            case 'D':
                return 13;
            case 'E':
                return 14;
            case 'F':
                return 15;
            case 'G':
                return 16;
            case 'H':
                return 17;
            case 'J':
                return 18;
            case 'K':
                return 19;
            case 'L':
                return 20;
            case 'M':
                return 21;
            case 'N':
                return 22;
            case 'P':
                return 23;
            case 'Q':
                return 24;
            case 'R':
                return 25;
            case 'T':
                return 26;
            case 'U':
                return 27;
            case 'W':
                return 28;
            case 'X':
                return 29;
            case 'Y':
                return 30;
            default:
                throw new IllegalArgumentException("非法字符: " + c);
        }
    }

    /**
     * 计算统一社会信用代码的校验位。
     * 输入长度必须为 17。
     */
    public static char calcCheckCode(String code17) {
        if (code17 == null || code17.length() != 17) {
            throw new IllegalArgumentException("统一社会信用代码前17位长度必须为17");
        }

        int sum = 0;
        for (int i = 0; i < 17; i++) {
            char c = code17.charAt(i);
            int value = charToValue(c);
            sum += value * WEIGHTS[i];
        }

        int mod = sum % 31;
        int checkCodeIndex = (31 - mod) % 31;
        return BASE_CODE_ARRAY[checkCodeIndex];
    }

    /**
     * 校验完整 18 位代码是否正确
     */
    public static boolean isValid(String code18) {
        if (code18 == null || code18.length() != 18) return false;
        char expected = calcCheckCode(code18.substring(0, 17));
        return expected == code18.charAt(17);
    }
}
