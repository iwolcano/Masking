package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.core.AbstractMasker;
import com.nbpromax.masking.util.AddressParser;

@MaskerType(
        value = "address",
        aliases = {"addr", "location"},
        description = "地址脱敏器，支持省市区街道详细地址的分级脱敏配置"
)
public class AddressMasker extends AbstractMasker {

    private final boolean keepProvince;
    private final boolean keepCity;
    private final boolean keepDistrict;
    private final boolean keepTown;
    private final boolean keepDetail;
    private final AddrCommunityMasker communityMasker;
    private AddrTownMasker townMasker;
    private AddrProvinceMasker provinceMasker;

    public AddressMasker() {
        this(Configuration.newDefault());
    }

    public AddressMasker(Configuration config) {
        super(config);
        // 判断配置决定各级是否脱敏
        this.keepProvince = configuration.getBool(MaskerConfKey.ADDR_KEEP_PROVINCE, false);
        this.keepCity = configuration.getBool(MaskerConfKey.ADDR_KEEP_CITY, false);
        this.keepDistrict = configuration.getBool(MaskerConfKey.ADDR_KEEP_DISTRICT, false);
        this.keepTown = configuration.getBool(MaskerConfKey.ADDR_KEEP_TOWN, false);
        this.keepDetail = configuration.getBool(MaskerConfKey.ADDR_KEEP_DETAIL, false);

        communityMasker = new AddrCommunityMasker(configuration);
        townMasker = new AddrTownMasker(configuration);
        provinceMasker = new AddrProvinceMasker(configuration);
    }

    @Override
    public String mask(String rawAddress) {
        if (rawAddress == null || rawAddress.trim().isEmpty()) return rawAddress;

        // 解析地址
        AddressParser.Address addr = AddressParser.parse(rawAddress);
        if (addr == null) return rawAddress;

        String provinceCode = null;
        String cityCode = null;
        String districtCode = null;
        String townCode = null;

        String maskedProvince = addr.getProvince();
        if (!keepProvince && maskedProvince != null) {
            maskedProvince = provinceMasker.mask(addr.getProvince());
            provinceCode = provinceMasker.maskKey(addr.getProvince());
        }

        String maskedCity = addr.getCity();
        if (!keepCity && maskedCity != null) {
            AddrCityMasker cityMasker = new AddrCityMasker(configuration, provinceCode);
            maskedCity = cityMasker.mask(addr.getCity());
            cityCode = cityMasker.maskKey(addr.getCity());
        }

        String maskedDistrict = addr.getDistrict();
        if (!keepDistrict && maskedDistrict != null) {
            AddrDistrictMasker districtMasker = new AddrDistrictMasker(configuration, provinceCode, cityCode);
            maskedDistrict = districtMasker.mask(addr.getDistrict());
            districtCode = districtMasker.maskKey(addr.getDistrict());
        }

        String maskedTown = addr.getTown();
        if (!keepTown && maskedTown != null) {
            maskedTown = townMasker.mask(addr.getTown());
            townCode = townMasker.maskKey(addr.getTown());
        }

        String maskedCommunity = addr.getDetail();
        if (!keepDetail && maskedCommunity != null) {
            maskedCommunity = communityMasker.mask(addr.getDetail());
        }

        // 拼接最终脱敏地址
        StringBuilder sb = new StringBuilder();
        if (maskedProvince != null) sb.append(maskedProvince);
        if (maskedCity != null) sb.append(maskedCity);
        if (maskedDistrict != null) sb.append(maskedDistrict);
        if (maskedTown != null) sb.append(maskedTown);
        if (maskedCommunity != null) sb.append(maskedCommunity);

        return sb.toString();
    }
}
