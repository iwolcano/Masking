package com.nbpromax.masking.masker.composite;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Combiner;
import com.nbpromax.masking.contract.CompositeMasker;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.contract.Splitter;
import com.nbpromax.masking.masker.simple.BankCardBinMasker;
import com.nbpromax.masking.masker.simple.NothingMasker;
import com.nbpromax.masking.masker.simple.NumberMasker;
import com.nbpromax.masking.util.Luhn;

import java.util.Arrays;
import java.util.List;

@MaskerType(
        value = "bankcard",
        aliases = {"bankCard", "cardNumber"},
        description = "银行卡号脱敏器，可选择保留BIN码和卡号主体部分"
)
public class BankCardMasker extends CompositeMasker {

    private final boolean keepBin;
    private final boolean keepBody;

    public BankCardMasker() {
        this(Configuration.newDefault());
    }

    public BankCardMasker(Configuration configuration) {
        super(configuration);
        this.keepBin = configuration.getBool(MaskerConfKey.BANKCARD_KEEP_BIN, true);
        this.keepBody = configuration.getBool(MaskerConfKey.BANKCARD_KEEP_BODY, false);
    }


    @Override
    protected Splitter createSplitter() {
        return raw -> {
            if (raw == null || raw.length() < 7) {
                throw new IllegalArgumentException("Invalid bank card number: " + raw);
            }
            String bin = raw.substring(0, 6);
            String body = raw.substring(6, raw.length() - 1);
            return Arrays.asList(bin, body);
        };
    }

    @Override
    protected Combiner createCombiner() {
        return parts -> {
            String bin = parts.get(0);
            String body = parts.get(1);
            String withoutCheck = bin + body;

            // 重新计算 Luhn 校验位
            String check = Luhn.calcCheckDigit(withoutCheck);

            return withoutCheck + check;
        };
    }

    @Override
    protected List<Masker> createPartMaskers() {
        return Arrays.asList(
                keepBin ? new NothingMasker(configuration) : new BankCardBinMasker(configuration),
                keepBody ? new NothingMasker(configuration) : new NumberMasker(configuration) // 使用 NumberMasker
        );
    }
}
