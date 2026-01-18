package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.KeyValueMasker;

import java.util.Map;
import java.util.regex.Pattern;

public class AddrCommunityMasker extends KeyValueMasker {
    private final String provinceCode;
    private final String cityCode;
    private final String districtCode;
    private final String townCode;
    private final NumberMasker numberMasker;

    public AddrCommunityMasker(Configuration configuration) {
        this(configuration, null, null, null, null);
    }

    public AddrCommunityMasker(Configuration configuration, String provinceCode, String cityCode, String districtCode, String townCode) {
        super(configuration, "addr_community");
        this.provinceCode = provinceCode;
        this.cityCode = cityCode;
        this.districtCode = districtCode;
        this.townCode = townCode;
        this.numberMasker = new NumberMasker(configuration);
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
        if (townCode != null && !townCode.isEmpty()) {
            Object rowTownCode = row.get("townCode");
            return townCode.equals(rowTownCode);
        }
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

        // 如果没有任何过滤条件，则不过滤
        return true;
    }

    @Override
    public String mask(String rawValue) {
        String maskedCommunity = super.mask(rawValue);

        String numberSuffix = "";
        java.util.regex.Matcher matcher = Pattern.compile("(\\d+号)$").matcher(rawValue.trim());
        if (matcher.find()) {
            numberSuffix = matcher.group(1);
        }

        // 拼接回脱敏后的社区名称
        return maskedCommunity + numberMasker.mask(numberSuffix);
    }
}

