package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.KeyValueMasker;

import java.util.Map;

public class AddrTownMasker extends KeyValueMasker {

    private final String provinceCode;
    private final String cityCode;
    private final String districtCode;

    public AddrTownMasker(Configuration configuration) {
        this(configuration, null, null, null);
    }

    public AddrTownMasker(Configuration configuration, String provinceCode, String cityCode, String districtCode) {
        super(configuration, "addr_town");
        this.provinceCode = provinceCode;
        this.cityCode = cityCode;
        this.districtCode = districtCode;
    }

    @Override
    protected String keyField() {
        return "code";
    }

    @Override
    protected String valueField() {
        return "name";
    }

    /**
     * 只对指定 townCode 的社区进行脱敏
     */
    @Override
    protected boolean filterRow(Map<String, Object> row) {
        // 优先使用最小非空的过滤条件
        if (districtCode != null && !districtCode.isEmpty()) {
            Object rowDistrictCode = row.get("districtCode");
            return districtCode.equals(rowDistrictCode);
        }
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
}

