package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.util.PinyinUtil;

public class PinyinMasker implements Masker {
    private final Masker delegate;

    public PinyinMasker(Masker delegate) {
        this.delegate = delegate;
    }

    @Override
    public String mask(String rawValue) {
        String maskedName = delegate.mask(rawValue);
        return PinyinUtil.toPinyin(maskedName);
    }
}
