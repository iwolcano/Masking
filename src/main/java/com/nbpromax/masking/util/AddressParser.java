package com.nbpromax.masking.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddressParser {

    private static final String ADDRESS_REGEX =
            "^(?<province>北京市|上海市|天津市|重庆市|[^省]+省|[^自治区]+自治区|[^行政区]+特别行政区|中国澳门|中国香港)" +
                    "(?<city>[^市]+市|.+盟|.+地区|.+自治州)?" +
                    "(?<district>[^区县]+区|[^区县]+县|[^区县]+旗)?" +
                    "(?<town>[^镇乡街道社区]+镇|[^镇乡街道社区]+乡|[^镇乡街道社区]+街道|[^社区]+社区)?" +
                    "(?<detail>.*)$";


    private static final Pattern PATTERN = Pattern.compile(ADDRESS_REGEX);

    public static Address parse(String address) {
        if (address == null || address.trim().isEmpty()) {
            return null;
        }

        Matcher matcher = PATTERN.matcher(address.trim());
        if (matcher.find()) {
            String province = matcher.group("province");
            String city = matcher.group("city");
            String district = matcher.group("district");
            String town = matcher.group("town");
            String detail = matcher.group("detail");

            return new Address(province, city, district, town, detail);
        }

        return null;
    }

    public static class Address {
        private String province;
        private String city;
        private String district;
        private String town;
        private String detail;

        public Address(String province, String city, String district, String town, String detail) {
            this.province = province;
            this.city = city;
            this.district = district;
            this.town = town;
            this.detail = detail;
        }

        public String getProvince() {
            return province;
        }

        public String getCity() {
            return city;
        }

        public String getDistrict() {
            return district;
        }

        public String getTown() {
            return town;
        }

        public String getDetail() {
            return detail;
        }

        @Override
        public String toString() {
            return "Province: " + province + "\n" +
                    "City: " + city + "\n" +
                    "District: " + district + "\n" +
                    "Town: " + town + "\n" +
                    "Detail: " + detail;
        }
    }
}
