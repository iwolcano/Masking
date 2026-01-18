package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.ListDataMasker;

import java.util.Arrays;
import java.util.List;

public class PhoneNumberPrefixMasker extends ListDataMasker {

    public PhoneNumberPrefixMasker(Configuration configuration) {
        super(configuration, "phone_number_prefix");
    }

    @Override
    protected List<String> keys() {
        return Arrays.asList("chinaMobile", "chinaUnicom", "chinaTelecom");
    }
}