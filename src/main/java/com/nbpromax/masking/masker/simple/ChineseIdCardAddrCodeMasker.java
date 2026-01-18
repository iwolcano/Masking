package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.ListDataMasker;

import java.util.Arrays;
import java.util.List;

public class ChineseIdCardAddrCodeMasker extends ListDataMasker {

    public ChineseIdCardAddrCodeMasker(Configuration configuration) {
        super(configuration, "chinese_id_card");
    }

    @Override
    protected List<String> keys() {
        return Arrays.asList("addrCode");
    }
}
