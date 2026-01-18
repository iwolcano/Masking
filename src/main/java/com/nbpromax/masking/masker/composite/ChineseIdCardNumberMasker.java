package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.core.AbstractMasker;
import com.nbpromax.masking.masker.simple.ChineseIdCardAddrCodeMasker;
import com.nbpromax.masking.masker.simple.DateTimeMasker;
import com.nbpromax.masking.masker.simple.NothingMasker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * ChineseIdCardNumberMasker 中文身份证号码脱敏器
 * <p>
 * 功能：
 * - 将身份证号拆分为 4 个部分：地址码（前6位）、出生日期码（7-14位）、顺序码（15-17位）、校验码（第18位）
 * - 地址码、出生日期码、顺序码可根据配置选择是否保留原值或脱敏
 * - 校验码由前17位重新计算，保证身份证格式合法
 * - 顺序码脱敏时保持奇偶性，保证性别对应
 * <p>
 * 使用场景：
 * - 对真实身份证号进行脱敏处理，同时保证数据格式合法和性别一致
 */
@MaskerType(
        value = "chineseIdCard",
        aliases = {"idCard", "idNumber"},
        description = "中文身份证号脱敏器，可选择保留地址、出生日期和顺序码"
)
public class ChineseIdCardNumberMasker extends CompositeMasker {

    public ChineseIdCardNumberMasker() {
        this(Configuration.newDefault());
    }

    public ChineseIdCardNumberMasker(Configuration configuration) {
        super(configuration);
    }

    /**
     * 根据前17位计算身份证校验码
     */
    public static String calculateCheckCode(String id17) {
        if (id17 == null || id17.length() != 17) {
            throw new IllegalArgumentException("前17位身份证号码长度必须为17");
        }
        int[] weight = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
        char[] validate = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            int num = Character.getNumericValue(id17.charAt(i));
            sum += num * weight[i];
        }
        return String.valueOf(validate[sum % 11]);
    }

    @Override
    protected Splitter createSplitter() {
        return rawId -> {
            if (rawId == null || rawId.length() != 18) {
                throw new IllegalArgumentException("身份证号必须为18位");
            }
            List<String> parts = new ArrayList<>();
            parts.add(rawId.substring(0, 6));   // 地址码
            parts.add(rawId.substring(6, 14));  // 出生日期码
            parts.add(rawId.substring(14, 17)); // 顺序码
            parts.add(rawId.substring(17));     // 校验码
            return parts;
        };
    }

    @Override
    protected Combiner createCombiner() {
        return maskedParts -> {
            if (maskedParts.size() != 4) {
                throw new IllegalArgumentException("身份证拆分后的部分数量必须为4");
            }
            String partialId = maskedParts.get(0) + maskedParts.get(1) + maskedParts.get(2);
            String checkCode = calculateCheckCode(partialId);
            return partialId + checkCode;
        };
    }

    @Override
    protected List<Masker> createPartMaskers() {
        boolean keepAddr = configuration.getBool(MaskerConfKey.IDCARD_ADDR_KEEP, false);
        boolean keepBirth = configuration.getBool(MaskerConfKey.IDCARD_BIRTH_KEEP, false);
        boolean keepSeq = configuration.getBool(MaskerConfKey.IDCARD_SEQ_KEEP, false);

        // 从配置中获取身份证出生日期相关的 datetime 配置
        Configuration birthConf = Configuration.newDefault();
        birthConf.set(MaskerConfKey.DATETIME_FORMAT_IN, configuration.getString(MaskerConfKey.IDCARD_BIRTH_FORMAT_IN, "yyyyMMdd"));
        birthConf.set(MaskerConfKey.DATETIME_FORMAT_OUT, configuration.getString(MaskerConfKey.IDCARD_BIRTH_FORMAT_OUT, "yyyyMMdd"));
        birthConf.set(MaskerConfKey.DATETIME_OFFSET_DAYS, configuration.getInt(MaskerConfKey.IDCARD_BIRTH_OFFSET_DAYS, 0));
        birthConf.set(MaskerConfKey.DATETIME_OFFSET_SECONDS, configuration.getInt(MaskerConfKey.IDCARD_BIRTH_OFFSET_SECONDS, 0));
        birthConf.set(MaskerConfKey.DATETIME_PRECISION, configuration.getString(MaskerConfKey.IDCARD_BIRTH_PRECISION, "DAY"));

        Masker addrMasker = keepAddr ? raw -> raw : new ChineseIdCardAddrCodeMasker(configuration);
        Masker birthMasker = keepBirth ? raw -> raw : new DateTimeMasker(birthConf);
        Masker seqMasker = keepSeq ? raw -> raw : new SequenceMasker(configuration);
        Masker checkMasker = new NothingMasker(configuration); // 由Combiner计算

        return Arrays.asList(addrMasker, birthMasker, seqMasker, checkMasker);
    }

    /**
     * 顺序码脱敏，保持奇偶性对应性别
     */
    public static class SequenceMasker extends AbstractMasker {
        public SequenceMasker(Configuration configuration) {
            super(configuration);
        }

        @Override
        public String mask(String rawValue) {
            if (rawValue == null || rawValue.length() != 3) return "001";
            int original = Integer.parseInt(rawValue);
            boolean isMale = original % 2 == 1;
            Random random = new Random(getSeed() ^ rawValue.hashCode());
            int newSeq;
            do {
                newSeq = random.nextInt(999) + 1; // 1~999
            } while ((newSeq % 2 == 1) != isMale);
            return String.format("%03d", newSeq);
        }
    }

}
