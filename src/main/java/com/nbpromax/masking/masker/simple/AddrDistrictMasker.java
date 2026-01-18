package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.KeyValueMasker;

import java.util.Map;

public class AddrDistrictMasker extends KeyValueMasker {

    private final String cityCode;
    private final String provinceCode;

    public AddrDistrictMasker(Configuration configuration) {
        this(configuration, null, null);
    }

    public AddrDistrictMasker(Configuration configuration, String provinceCode, String cityCode) {
        super(configuration, "addr_district");
        this.provinceCode = provinceCode;
        this.cityCode = cityCode;
    }

    @Override
    protected boolean filterRow(Map<String, Object> row) {
        if (cityCode != null && !cityCode.isEmpty()) {
            Object rowCityCode = row.get("cityCode");
            return cityCode.equals(rowCityCode);
        }
        if (provinceCode != null && !provinceCode.isEmpty()) {
            Object rowProvinceCode = row.get("provinceCode");
            return provinceCode.equals(rowProvinceCode);
        }

        return true;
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
