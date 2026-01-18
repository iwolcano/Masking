package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.ListDataMasker;

import java.util.Arrays;
import java.util.List;

/**
 * 省份简称脱敏
 * - 输入省份简称（如 "粤"）返回一致性脱敏省份（如 "京"、"沪" 等）
 */

public class SimpleProvinceMasker extends ListDataMasker {

    private static final String RESOURCE_FILE = "simple_province"; // basedata/simple_province.json

    public SimpleProvinceMasker(Configuration configuration) {
        super(configuration, RESOURCE_FILE);
    }

    @Override
    protected List<String> keys() {
        return Arrays.asList("province");
    }
}
