package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.AlphanumericMasker;
import com.nbpromax.masking.masker.simple.CertificateLetterMasker;
import com.nbpromax.masking.masker.simple.NothingMasker;

import java.util.Arrays;
import java.util.List;

@MaskerType(
        value = "hmPermit",
        aliases = {"passCard", "entryPermit"},
        description = "港澳通行证脱敏器，可选择保留前缀和主体部分"
)
public class HMPermitMasker extends CompositeMasker {

    private final boolean keepPrefix;
    private final boolean keepBody;

    public HMPermitMasker() {
        this(Configuration.newDefault());
    }

    public HMPermitMasker(Configuration configuration) {
        super(configuration);
        this.keepPrefix = configuration.getBool(MaskerConfKey.HMPERMIT_KEEP_PREFIX, true);
        this.keepBody = configuration.getBool(MaskerConfKey.HMPERMIT_KEEP_BODY, false);
    }

    @Override
    protected Splitter createSplitter() {
        return raw -> {
            if (raw == null || raw.length() < 2) {
                throw new IllegalArgumentException("Invalid pass card number: " + raw);
            }

            String prefix = raw.substring(0, 1);
            String body = raw.substring(1); // 剩余数字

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
                keepPrefix ? new NothingMasker(configuration) : new CertificateLetterMasker(configuration),
                keepBody ? new NothingMasker(configuration) : new AlphanumericMasker(configuration)
        );
    }
}
