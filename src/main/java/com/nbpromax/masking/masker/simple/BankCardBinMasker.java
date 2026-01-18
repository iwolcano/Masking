package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.ListDataMasker;

import java.util.Arrays;
import java.util.List;

public class BankCardBinMasker extends ListDataMasker {

    public BankCardBinMasker(Configuration configuration) {
        super(configuration, "card_bin");
    }

    @Override
    protected List<String> keys() {
        return Arrays.asList("bin");
    }
}