package com.nbpromax.masking.util;

public class Luhn {

    /**
     * 计算给定数字字符串的校验位（Check Digit）。
     * <p>
     * 该方法使用类似 Luhn 算法的逻辑：
     * 从右向左处理数字字符串，每隔一位乘以 2（即从倒数第二位开始），
     * 如果乘积大于 9，则减去 9。然后将所有数字求和。
     * 校验位等于使总和能被 10 整除的最小非负整数。
     * </p>
     *
     * @param numberWithoutCheck 不包含校验位的数字字符串，必须只包含数字字符
     * @return 对应的校验位字符串（单个字符）
     * @throws IllegalArgumentException 如果输入为 null、空字符串，或者包含非数字字符
     * @example calcCheckDigit(" 7992739871 ") 返回 "3"
     */
    public static String calcCheckDigit(String numberWithoutCheck) {
        if (numberWithoutCheck == null || numberWithoutCheck.isEmpty()) {
            throw new IllegalArgumentException("Number is empty");
        }

        int sum = 0;
        boolean alternate = true; // 从右向左，第二位开始乘2
        for (int i = numberWithoutCheck.length() - 1; i >= 0; i--) {
            char c = numberWithoutCheck.charAt(i);
            if (!Character.isDigit(c)) {
                throw new IllegalArgumentException("Invalid character in number: " + c);
            }
            int n = c - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }

        int mod = sum % 10;
        int checkDigit = (mod == 0) ? 0 : (10 - mod);
        return String.valueOf(checkDigit);
    }
}
