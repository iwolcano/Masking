package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.EmailDomainMasker;
import com.nbpromax.masking.masker.simple.PinyinMasker;

import java.util.Arrays;
import java.util.List;

/**
 * EmailMasker
 * - 可选保留本地部分(local part)
 * - 可选保留域名部分(domain)
 * - 对空值、无@情况提供容错处理
 */
@MaskerType(
        value = "email",
        aliases = {"mail", "emailAddress"},
        description = "邮箱地址脱敏器，可选择保留本地部分和域名部分"
)
public class EmailMasker extends CompositeMasker {

    private static final String DEFAULT_LOCAL = "masked";
    private static final String DEFAULT_DOMAIN = "unknown.com";

    public EmailMasker() {
        this(Configuration.newDefault());
    }

    public EmailMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    protected Splitter createSplitter() {
        return rawValue -> {
            if (rawValue == null || rawValue.trim().isEmpty() || !rawValue.contains("@")) {
                // 返回默认结构，保证和 PartMaskers 数量匹配
                return Arrays.asList(DEFAULT_LOCAL, DEFAULT_DOMAIN);
            }
            String[] parts = rawValue.split("@", 2);
            if (parts.length < 2) {
                return Arrays.asList(parts[0], DEFAULT_DOMAIN);
            }
            return Arrays.asList(parts[0], parts[1]);
        };
    }

    @Override
    protected Combiner createCombiner() {
        return parts -> String.join("@", parts);
    }

    @Override
    protected List<Masker> createPartMaskers() {
        boolean keepLocalPart = configuration.getBool(MaskerConfKey.EMAIL_LOCAL_KEEP, false);
        boolean keepDomain = configuration.getBool(MaskerConfKey.EMAIL_DOMAIN_KEEP, false);

        PinyinMasker prefixMasker = new PinyinMasker(new ChineseNameMasker(configuration));
        EmailDomainMasker domainMasker = new EmailDomainMasker(configuration);

        Masker localPartMasker = keepLocalPart ? raw -> raw : prefixMasker;
        Masker domainPartMasker = keepDomain ? raw -> raw : domainMasker;

        return Arrays.asList(localPartMasker, domainPartMasker);
    }
}
