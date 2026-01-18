package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.KeyValueMasker;

import java.util.Arrays;
import java.util.List;

@MaskerType(
        value = "securityCode",
        aliases = {"secCode"},
        description = "证券代码脱敏器，基于键值映射的安全代码脱敏"
)
public class SecurityCodeMasker extends KeyValueMasker {

    public SecurityCodeMasker() {
        this(Configuration.newDefault());
    }

    public SecurityCodeMasker(Configuration config) {
        super(config, "security");
    }

    @Override
    protected String keyField() {
        return "code";
    }

    @Override
    protected String valueField() {
        return "name";
    }

    @Override
    protected List<String> keys() {
        return Arrays.asList("security");
    }

    /**
     * 使用 maskKey 逻辑
     */
    @Override
    public String mask(String rawCode) {
        return maskKey(rawCode);
    }
}
