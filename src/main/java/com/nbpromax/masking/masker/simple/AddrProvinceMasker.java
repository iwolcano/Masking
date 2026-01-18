package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.KeyValueMasker;

public class AddrProvinceMasker extends KeyValueMasker {

    public AddrProvinceMasker(Configuration config) {
        super(config, "addr_province");
    }

    @Override
    protected String keyField() {
        return "code";
    }

    @Override
    protected String valueField() {
        return "name";
    }
}
