package com.nbpromax.masking.util;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.HanyuPinyinVCharType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

/**
 * Utility class for converting Chinese characters to Pinyin
 */
public class PinyinUtil {

    private static final HanyuPinyinOutputFormat DEFAULT_FORMAT = new HanyuPinyinOutputFormat();

    static {
        DEFAULT_FORMAT.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        DEFAULT_FORMAT.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        DEFAULT_FORMAT.setVCharType(HanyuPinyinVCharType.WITH_V);
    }

    /**
     * Convert Chinese string to Pinyin using default format.
     * Non-Chinese characters are retained.
     *
     * @param chinese Chinese string
     * @return Pinyin string
     */
    public static String toPinyin(String chinese) {
        return toPinyin(chinese, DEFAULT_FORMAT, "", true);
    }

    /**
     * Convert Chinese string to Pinyin with options.
     *
     * @param chinese          Chinese string
     * @param format           HanyuPinyinOutputFormat
     * @param separator        separator between pinyin of each character
     * @param retainNonChinese whether to retain non-Chinese characters
     * @return Pinyin string
     */
    public static String toPinyin(String chinese, HanyuPinyinOutputFormat format, String separator, boolean retainNonChinese) {
        if (chinese == null || chinese.isEmpty()) {
            return "";
        }
        try {
            return PinyinHelper.toHanYuPinyinString(chinese, format, separator, retainNonChinese);
        } catch (BadHanyuPinyinOutputFormatCombination e) {
            throw new RuntimeException("Failed to convert to Pinyin", e);
        }
    }

    /**
     * Convenience method: convert Chinese to uppercase Pinyin without tone, retain non-Chinese characters
     */
    public static String toUppercasePinyin(String chinese) {
        HanyuPinyinOutputFormat format = new HanyuPinyinOutputFormat();
        format.setCaseType(HanyuPinyinCaseType.UPPERCASE);
        format.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
        format.setVCharType(HanyuPinyinVCharType.WITH_V);
        return toPinyin(chinese, format, "", true);
    }
}
