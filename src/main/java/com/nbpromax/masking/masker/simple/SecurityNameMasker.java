package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.KeyValueMasker;

import java.util.Arrays;
import java.util.List;

@MaskerType(
        value = "securityName",
        aliases = {"security", "secName"},
        description = "证券名称脱敏器，基于键值映射的安全名称脱敏"
)
public class SecurityNameMasker extends KeyValueMasker {

    public SecurityNameMasker() {
        this(Configuration.newDefault());
    }

    public SecurityNameMasker(Configuration config) {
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
     * 使用 maskValue 逻辑
     */
    @Override
    public String mask(String rawName) {
        return maskValue(rawName);
    }
}
