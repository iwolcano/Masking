package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.AbstractMasker;

/**
 * NothingMasker
 * - 不进行任何脱敏
 * - 直接返回原始值
 */
public class NothingMasker extends AbstractMasker {

    public NothingMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    public String mask(String original) {
        return original;
    }
}
