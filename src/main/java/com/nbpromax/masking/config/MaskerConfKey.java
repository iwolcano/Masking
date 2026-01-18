package com.nbpromax.masking.config;

/**
 * 全局配置 Key 常量集中定义类。
 * 用于所有 Masker 在读取 Configuration 时保持一致的 key 命名。
 */
public final class MaskerConfKey {
    // 通用
    public static final String MASKER_SEED = "seed";
    // 数字脱敏
    public static final String NUMBER_OUTPUT_LENGTH = "number.output.length";
    public static final String NUMBER_OUTPUT_MIN = "number.output.min";
    public static final String NUMBER_OUTPUT_MAX = "number.output.max";
    // 电话号码脱敏
    public static final String PHONE_PREFIX_KEEP = "phonenumber.prefix.keep";
    public static final String PHONE_TAIL_LENGTH = "phonenumber.tail.length";
    // 中文姓名脱敏
    public static final String NAME_SURNAME_KEEP = "chinesename.surname.keep";
    // 邮箱脱敏
    public static final String EMAIL_LOCAL_KEEP = "email.local.keep";
    public static final String EMAIL_DOMAIN_KEEP = "email.domain.keep";
    // 日期时间脱敏
    public static final String DATETIME_DEFAULT = "datetime.default";
    public static final String DATETIME_FORMAT_IN = "datetime.format.in";
    public static final String DATETIME_FORMAT_OUT = "datetime.format.out";
    public static final String DATETIME_OFFSET_DAYS = "datetime.offset.days";
    public static final String DATETIME_OFFSET_SECONDS = "datetime.offset.seconds";
    public static final String DATETIME_PRECISION = "datetime.precision";// 精度控制：YEAR, MONTH, DAY, HOUR, MINUTE, SECOND
    // 身份证脱敏
    public static final String IDCARD_ADDR_KEEP = "idcard.addr.keep";
    public static final String IDCARD_BIRTH_KEEP = "idcard.birth.keep";
    public static final String IDCARD_SEQ_KEEP = "idcard.seq.keep";
    public static final String IDCARD_BIRTH_FORMAT_IN = "idcard.birth.format.in";
    public static final String IDCARD_BIRTH_FORMAT_OUT = "idcard.birth.format.out";
    public static final String IDCARD_BIRTH_OFFSET_DAYS = "idcard.birth.offset.days";
    public static final String IDCARD_BIRTH_OFFSET_SECONDS = "idcard.birth.offset.seconds";
    public static final String IDCARD_BIRTH_PRECISION = "idcard.birth.precision";
    // IP 地址脱敏
    public static final String IPV4_PRESERVE_PREFIX = "ipaddr.v4.preserve.prefix";
    public static final String IPV6_PRESERVE_PREFIX = "ipaddr.v6.preserve.prefix";
    // MAC 地址脱敏
    public static final String MAC_PRESERVE_PREFIX = "macaddr.preserve.prefix";
    public static final String MAC_SEPARATOR = "macaddr.separator";
    // 车牌脱敏
    public static final String LICENSE_PLATE_BODY_KEEP_LETTERS = "licenseplate.body.keep.letters";
    public static final String LICENSE_PLATE_BODY_KEEP_DIGITS = "licenseplate.body.keep.digits";
    public static final String LICENSE_PLATE_KEEP_PROVINCE = "licenseplate.keep.province";
    public static final String LICENSE_PLATE_KEEP_LETTER = "licenseplate.keep.letter";
    public static final String LICENSE_PLATE_KEEP_BODY = "licenseplate.keep.body";
    // 银行卡相关
    public static final String BANKCARD_KEEP_BIN = "bankcard.keep.bin";
    public static final String BANKCARD_KEEP_BODY = "bankcard.keep.body";
    // 护照相关
    public static final String PASSPORT_KEEP_PREFIX = "passport.keep.prefix";  // 是否保留字母前缀
    public static final String PASSPORT_KEEP_BODY = "passport.keep.body";    // 是否保留数字部分
    // 字母数字
    public static final String ALPHANUMERIC_KEEP_LETTERS = "alphanumeric.keep.letters";
    public static final String ALPHANUMERIC_KEEP_DIGITS = "alphanumeric.keep.digits";
    // 港澳通行证
    public static final String HMPERMIT_KEEP_PREFIX = "hmpermit.keep.prefix";  // 是否保留字母前缀
    public static final String HMPERMIT_KEEP_BODY = "hmpermit.keep.body";    // 是否保留数字部分
    //统一社会信用代码 USCC
    public static final String USCC_KEEP_DEPT = "uscc.keep.dept";         // 是否保留第1位
    public static final String USCC_KEEP_ORGTYPE = "uscc.keep.orgtype";   // 是否保留第2位
    public static final String USCC_KEEP_AREA = "uscc.keep.area";         // 是否保留行政区划码（3-8位）
    public static final String USCC_KEEP_SEQ = "uscc.keep.seq";           // 是否保留主体识别码（9-17位）
    // 地址脱敏相关
    public static final String ADDR_KEEP_PROVINCE = "addr.keep.province";
    public static final String ADDR_KEEP_CITY = "addr.keep.city";
    public static final String ADDR_KEEP_DISTRICT = "addr.keep.district";
    public static final String ADDR_KEEP_TOWN = "addr.keep.town";
    public static final String ADDR_KEEP_DETAIL = "addr.keep.detail";
    private MaskerConfKey() {
    }


}

