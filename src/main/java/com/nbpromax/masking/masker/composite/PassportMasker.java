package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.NothingMasker;
import com.nbpromax.masking.masker.simple.NumberMasker;

import java.util.Arrays;
import java.util.List;

@MaskerType(
        value = "passport",
        aliases = {"passportNumber"},
        description = "护照号码脱敏器，可选择保留前缀和主体部分"
)
public class PassportMasker extends CompositeMasker {

    private final boolean keepPrefix;
    private final boolean keepBody;

    public PassportMasker() {
        this(Configuration.newDefault());
    }

    public PassportMasker(Configuration configuration) {
        super(configuration);
        this.keepPrefix = configuration.getBool(MaskerConfKey.PASSPORT_KEEP_PREFIX, true);
        this.keepBody = configuration.getBool(MaskerConfKey.PASSPORT_KEEP_BODY, false);
    }

    @Override
    protected Splitter createSplitter() {
        return raw -> {
            if (raw == null || raw.length() < 2) {
                throw new IllegalArgumentException("Invalid passport number: " + raw);
            }

            String prefix = raw.substring(0, 1);
            String body = raw.substring(1); // 剩余全部

            return Arrays.asList(prefix, body);
        };
    }

    @Override
    protected Combiner createCombiner() {
        return parts -> String.join("", parts);
    }

    @Override
    protected List<Masker> createPartMaskers() {
        return Arrays.asList(
                keepPrefix ? new NothingMasker(configuration) : new NumberMasker(configuration),
                keepBody ? new NothingMasker(configuration) : new NumberMasker(configuration)
        );
    }
}
