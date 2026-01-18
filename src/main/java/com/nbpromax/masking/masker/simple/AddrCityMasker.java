package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.KeyValueMasker;

import java.util.Map;

/**
 * 城市脱敏器
 * 根据指定省份 code 筛选城市，并在同一省内随机脱敏
 */
public class AddrCityMasker extends KeyValueMasker {

    private final String provinceCode;

    public AddrCityMasker(Configuration configuration) {
        this(configuration, null);
    }

    public AddrCityMasker(Configuration configuration, String provinceCode) {
        super(configuration, "addr_city");
        this.provinceCode = provinceCode;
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
    protected boolean filterRow(Map<String, Object> row) {
        if (provinceCode == null) return true;
        return provinceCode.equals(row.get("provinceCode"));
    }
}

