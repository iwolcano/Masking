package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.CertificateLetterMasker;
import com.nbpromax.masking.masker.simple.LicensePlateBodyMasker;
import com.nbpromax.masking.masker.simple.NothingMasker;
import com.nbpromax.masking.masker.simple.SimpleProvinceMasker;

import java.util.Arrays;
import java.util.List;

/**
 * PlateMasker
 * - 支持对车牌号的省份、字母、主体部分分别脱敏
 * - 保留原有非字母数字字符，如·
 * - 可通过配置控制各部分是否脱敏
 */
@MaskerType(
        value = "licensePlate",
        aliases = {"plate", "carPlate"},
        description = "车牌号脱敏器，可选择保留省份、字母和主体部分"
)
public class LicensePlateMasker extends CompositeMasker {

    private final boolean keepProvince;
    private final boolean keepLetter;
    private final boolean keepBody;

    public LicensePlateMasker() {
        this(Configuration.newDefault());
    }

    public LicensePlateMasker(Configuration configuration) {
        super(configuration);
        this.keepProvince = configuration.getBool(MaskerConfKey.LICENSE_PLATE_KEEP_PROVINCE, false);
        this.keepLetter = configuration.getBool(MaskerConfKey.LICENSE_PLATE_KEEP_LETTER, false);
        this.keepBody = configuration.getBool(MaskerConfKey.LICENSE_PLATE_KEEP_BODY, false);
    }

    @Override
    protected Splitter createSplitter() {
        return raw -> {
            if (raw == null || raw.isEmpty()) return Arrays.asList("", "", "");

            String province = raw.substring(0, 1);
            String letter = raw.length() > 1 ? raw.substring(1, 2) : "";
            String body = raw.length() > 2 ? raw.substring(2) : "";

            return Arrays.asList(province, letter, body);
        };
    }

    @Override
    protected Combiner createCombiner() {
        return parts -> String.join("", parts);
    }

    @Override
    protected List<Masker> createPartMaskers() {
        return Arrays.asList(
                keepProvince ? new NothingMasker(configuration) : new SimpleProvinceMasker(configuration),
                keepLetter ? new NothingMasker(configuration) : new CertificateLetterMasker(configuration),
                keepBody ? new NothingMasker(configuration) : new LicensePlateBodyMasker(configuration)
        );
    }
}
