package com.nbpromax.masking.contract;


import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.AbstractMasker;

import java.util.List;

public abstract class CompositeMasker extends AbstractMasker {

    public CompositeMasker() {
        this(Configuration.newDefault());
    }

    public CompositeMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    public String mask(String rawValue) {
        Splitter splitter = createSplitter();
        Combiner combiner = createCombiner();
        List<Masker> partMaskers = createPartMaskers();

        List<String> parts = splitter.split(rawValue);

        if (parts.size() != partMaskers.size()) {
            throw new IllegalArgumentException("Number of split parts and maskers does not match");
        }

        for (int i = 0; i < parts.size(); i++) {
            parts.set(i, partMaskers.get(i).mask(parts.get(i)));
        }

        return combiner.combine(parts);
    }

    protected abstract Splitter createSplitter();

    protected abstract Combiner createCombiner();

    protected abstract List<Masker> createPartMaskers();
}
