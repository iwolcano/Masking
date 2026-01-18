package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.AlphanumericMasker;
import com.nbpromax.masking.masker.simple.NothingMasker;
import com.nbpromax.masking.util.USCCUtil;

import java.util.Arrays;
import java.util.List;

/**
 * USCCMasker - 统一社会信用代码脱敏
 * 18 位 USCC 分为：
 * 部门代码(1) | 机构类别(1) | 行政区划码(6) | 主体识别码(9) | 校验位(1)
 * 校验位不保留原值，由前 17 位重新计算
 */
@MaskerType(
        value = "uscc",
        aliases = {"unifiedSocialCreditCode", "socialCreditCode"},
        description = "统一社会信用代码脱敏器，可选择保留部门代码、机构类别、行政区划码和主体识别码"
)
public class USCCMasker extends CompositeMasker {

    private final boolean keepDept;
    private final boolean keepOrgType;
    private final boolean keepArea;
    private final boolean keepSeq;

    public USCCMasker() {
        this(Configuration.newDefault());
    }

    public USCCMasker(Configuration configuration) {
        super(configuration);
        this.keepDept = configuration.getBool(MaskerConfKey.USCC_KEEP_DEPT, true);
        this.keepOrgType = configuration.getBool(MaskerConfKey.USCC_KEEP_ORGTYPE, true);
        this.keepArea = configuration.getBool(MaskerConfKey.USCC_KEEP_AREA, false);
        this.keepSeq = configuration.getBool(MaskerConfKey.USCC_KEEP_SEQ, false);
    }

    @Override
    protected Splitter createSplitter() {
        return raw -> {
            if (raw == null || raw.length() != 18) {
                throw new IllegalArgumentException("统一社会信用代码必须为18位");
            }
            return Arrays.asList(
                    raw.substring(0, 1),    // 部门代码
                    raw.substring(1, 2),    // 机构类别
                    raw.substring(2, 8),    // 行政区划码 6 位
                    raw.substring(8, 17),   // 主体识别码 9 位
                    raw.substring(17)       // 校验位
            );
        };
    }

    @Override
    protected Combiner createCombiner() {
        return parts -> {
            String merged = String.join("", parts);
            if (merged.length() == 18) {
                char newCheck = USCCUtil.calcCheckCode(merged.substring(0, 17));
                return merged.substring(0, 17) + newCheck;
            }
            return merged;
        };
    }

    @Override
    protected List<Masker> createPartMaskers() {
        return Arrays.asList(
                keepDept ? new NothingMasker(configuration) : new AlphanumericMasker(configuration),
                keepOrgType ? new NothingMasker(configuration) : new AlphanumericMasker(configuration),
                keepArea ? new NothingMasker(configuration) : new AlphanumericMasker(configuration),
                keepSeq ? new NothingMasker(configuration) : new AlphanumericMasker(configuration),
                new NothingMasker(configuration) // 校验位由 Combiner 重算
        );
    }
}
