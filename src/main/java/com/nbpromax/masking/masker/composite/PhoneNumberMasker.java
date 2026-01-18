package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.NumberMasker;
import com.nbpromax.masking.masker.simple.PhoneNumberPrefixMasker;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * PhoneNumberMasker
 * - 可选保留前缀
 * - 尾部数字脱敏（使用 NumberMasker）
 * - 使用统一配置键（ConfKey）
 */
@MaskerType(
        value = "phone",
        aliases = {"phoneNumber", "mobile"},
        description = "电话号码脱敏器，可选择保留前缀部分"
)
public class PhoneNumberMasker extends CompositeMasker {

    private final PhoneNumberPrefixMasker prefixMasker;
    private final Configuration configuration;

    public PhoneNumberMasker() {
        this(Configuration.newDefault());
    }

    public PhoneNumberMasker(Configuration configuration) {
        super(configuration);
        this.configuration = configuration;
        this.prefixMasker = new PhoneNumberPrefixMasker(configuration);
    }

    @Override
    protected Splitter createSplitter() {
        return original -> {
            if (original == null || original.isEmpty()) {
                return Collections.emptyList();
            }
            // 默认：手机号前三位为号段前缀
            String prefix = original.length() >= 3 ? original.substring(0, 3) : original;
            String tail = original.length() > 3 ? original.substring(3) : "";
            return Arrays.asList(prefix, tail);
        };
    }

    @Override
    protected Combiner createCombiner() {
        return new Combiner() {
            @Override
            public String combine(List<String> parts) {
                return String.join("", parts);
            }
        };
    }

    @Override
    protected List<Masker> createPartMaskers() {
        boolean keepPrefix = configuration.getBool(MaskerConfKey.PHONE_PREFIX_KEEP, false);

        Masker prefixPartMasker = keepPrefix
                ? rawValue -> rawValue
                : prefixMasker;

        return Arrays.asList(
                prefixPartMasker,
                rawValue -> {

                    configuration.set(MaskerConfKey.NUMBER_OUTPUT_LENGTH,
                            configuration.getInt(MaskerConfKey.PHONE_TAIL_LENGTH, 8));
                    NumberMasker tailMasker = new NumberMasker(configuration);
                    return tailMasker.mask(rawValue);
                }
        );
    }
}
