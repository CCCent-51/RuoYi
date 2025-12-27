package com.ruoyi.system.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IpRegistryResponse {
    private String ip;
    private String type;
    private String hostname;
    private Carrier carrier;
    private Company company;
    private Connection connection;
    private Currency currency;
    private Location location;
    private Security security;

    @JsonProperty("time_zone")
    private TimeZone timeZone;

    /**
     * 运营商信息
     */
    @Data
    public static class Carrier {
        private String name;
        private String mcc;
        private String mnc;
    }

    /**
     * 公司信息
     */
    @Data
    public static class Company {
        private String domain;
        private String name;
        private String type;
    }

    /**
     * 连接信息
     */
    @Data
    public static class Connection {
        private String asn;
        private String domain;
        private String organization;
        private String route;
        private String type;
    }

    /**
     * 货币信息
     */
    @Data
    public static class Currency {
        private String code;
        private String name;
        private String nameNative;

        @JsonProperty("name_native")
        public void setNameNative(String nameNative) {
            this.nameNative = nameNative;
        }

        @JsonProperty("name_native")
        public String getNameNative() {
            return nameNative;
        }

        private String plural;
        private String pluralNative;

        @JsonProperty("plural_native")
        public void setPluralNative(String pluralNative) {
            this.pluralNative = pluralNative;
        }

        @JsonProperty("plural_native")
        public String getPluralNative() {
            return pluralNative;
        }

        private String symbol;
        private String symbolNative;

        @JsonProperty("symbol_native")
        public void setSymbolNative(String symbolNative) {
            this.symbolNative = symbolNative;
        }

        @JsonProperty("symbol_native")
        public String getSymbolNative() {
            return symbolNative;
        }

        private Format format;

        /**
         * 货币格式
         */
        @Data
        public static class Format {
            @JsonProperty("decimal_separator")
            private String decimalSeparator;

            @JsonProperty("group_separator")
            private String groupSeparator;

            private Negative negative;
            private Positive positive;

            /**
             * 负数格式
             * 前后缀
             */
            @Data
            public static class Negative {
                private String prefix;
                private String suffix;
            }

            /**
             * 正数格式
             * 前后缀
             */
            @Data
            public static class Positive {
                private String prefix;
                private String suffix;
            }
        }
    }

    /**
     * 地理位置信息
     */
    @Data
    public static class Location {
        private Continent continent;
        private Country country;
        private Region region;
        private String city;
        private String postal;
        private Double latitude;
        private Double longitude;
        private Language language;

        @JsonProperty("in_eu")
        private Boolean inEu;

        /**
         * 大洲信息
         */
        @Data
        public static class Continent {
            private String code;
            private String name;
        }

        /**
         * 国家信息
         */
        @Data
        public static class Country {
            private Integer area;    //区域代码
            private List<String> borders;

            @JsonProperty("calling_code")
            private String callingCode;  // 调用代码

            private String capital;  //首都
            private String code; // 国家代码
            private String name; // 国家名称
            private Integer population; // 人口

            @JsonProperty("population_density")
            private Double populationDensity; // 人口密度

            private Flag flag;
            private List<String> languages;
            private String tld;

            /**
             * 国旗信息
             */
            @Data
            public static class Flag {
                private String emoji;
                private String emojiUnicode;

                @JsonProperty("emojitwo")
                private String emojiTwo;

                private String noto;
                private String twemoji;
                private String wikimedia;
            }
        }

        /**
         * 地区/省份信息
         */
        @Data
        public static class Region {
            private String code;
            private String name;
        }

        /**
         * 语言信息
         */
        @Data
        public static class Language {
            private String code;
            private String name;
            private String nativeName;

            @JsonProperty("native")
            public void setNativeName(String nativeName) {
                this.nativeName = nativeName;
            }

            @JsonProperty("native")
            public String getNativeName() {
                return nativeName;
            }
        }
    }

    /**
     * 安全信息
     */
    @Data
    public static class Security {
        @JsonProperty("is_abuser")
        private Boolean isAbuser;  // 滥用者

        @JsonProperty("is_attacker")
        private Boolean isAttacker;  //攻击者

        @JsonProperty("is_bogon")
        private Boolean isBogon;

        @JsonProperty("is_cloud_provider")
        private Boolean isCloudProvider;

        @JsonProperty("is_proxy")
        private Boolean isProxy;  //代理

        @JsonProperty("is_relay")
        private Boolean isRelay;

        @JsonProperty("is_tor")
        private Boolean isTor;

        @JsonProperty("is_tor_exit")
        private Boolean isTorExit;

        @JsonProperty("is_vpn")
        private Boolean isVpn;  //vpn

        @JsonProperty("is_anonymous")
        private Boolean isAnonymous;

        @JsonProperty("is_threat")
        private Boolean isThreat; // 威胁
    }

    /**
     * 时区信息
     */
    @Data
    public static class TimeZone {
        private String id;
        private String abbreviation;

        @JsonProperty("current_time")
        private String currentTime;

        private String name;
        private Integer offset;

        @JsonProperty("in_daylight_saving")
        private Boolean inDaylightSaving;
    }

}
