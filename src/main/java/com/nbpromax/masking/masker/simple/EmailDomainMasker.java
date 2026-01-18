package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.core.ListDataMasker;

import java.util.Arrays;
import java.util.List;

/**
 * Email 域名脱敏器
 * 继承 ListDataMasker，使用 basedata/email_domain.json 作为数据源
 */
public class EmailDomainMasker extends ListDataMasker {

    public EmailDomainMasker(Configuration configuration) {
        super(configuration, "email_domain");
    }

    @Override
    protected List<String> keys() {
        return Arrays.asList("domains");
    }
}
