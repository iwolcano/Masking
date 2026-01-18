package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.ChineseGivenNameMasker;
import com.nbpromax.masking.masker.simple.ChineseSurnameMasker;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@MaskerType(
        value = "chineseName",
        aliases = {"cnName", "nameMasker"},
        description = "中文姓名脱敏器，可选择保留姓氏"
)
public class ChineseNameMasker extends CompositeMasker {

    public ChineseNameMasker(Configuration configuration) {
        super(configuration);
    }

    public ChineseNameMasker() {
        this(Configuration.newDefault());
    }

    @Override
    protected Splitter createSplitter() {
        return rawValue -> {
            List<String> parts = new ArrayList<>();
            if (rawValue == null || rawValue.isEmpty()) {
                parts.add(""); // surname
                parts.add(""); // given name
                return parts;
            }
            String surname = rawValue.substring(0, 1);
            String givenName = rawValue.length() > 1 ? rawValue.substring(1) : "";
            parts.add(surname);
            parts.add(givenName);
            return parts;
        };
    }

    @Override
    protected Combiner createCombiner() {
        return parts -> String.join("", parts);
    }

    @Override
    protected List<Masker> createPartMaskers() {
        // 是否保留姓氏
        boolean keepSurname = configuration.getBool(MaskerConfKey.NAME_SURNAME_KEEP, false);

        Masker surnameMasker = keepSurname
                ? raw -> raw // 保留原姓氏
                : new ChineseSurnameMasker(configuration);

        Masker givenNameMasker = new ChineseGivenNameMasker(configuration);

        return Arrays.asList(surnameMasker, givenNameMasker);
    }
}
