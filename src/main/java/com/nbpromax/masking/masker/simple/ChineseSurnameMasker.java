package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.ListDataMasker;

import java.util.Arrays;
import java.util.List;

public class ChineseSurnameMasker extends ListDataMasker {

    public ChineseSurnameMasker(Configuration configuration) {
        super(configuration, "chinese_name");
    }

    @Override
    protected List<String> keys() {
        return Arrays.asList("surnames");
    }
}
