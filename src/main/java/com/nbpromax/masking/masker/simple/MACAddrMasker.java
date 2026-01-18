package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.core.AbstractMasker;

import java.util.Random;

/**
 * MACAddrMasker
 * - 支持一致性脱敏
 * - 保留前 N 段（默认前 3 段）
 * - 保留原始分隔符（默认）
 * - 可通过配置统一输出分隔符
 */
@MaskerType(
        value = "mac",
        aliases = {"macaddr", "macaddress"},
        description = "MAC地址脱敏器，支持保留前N段和分隔符配置"
)
public class MACAddrMasker extends AbstractMasker {

    public MACAddrMasker() {
        this(Configuration.newDefault());
    }

    public MACAddrMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    public String mask(String original) {
        if (original == null || original.isEmpty()) return null;

        // 配置：保留前几段
        int preservePrefix = configuration.getInt(MaskerConfKey.MAC_PRESERVE_PREFIX, 3);

        // 配置：输出统一分隔符，默认 null 表示保持原样
        String outputSeparator = configuration.getString(MaskerConfKey.MAC_SEPARATOR, null);

        // 标准化输入
        String normalized = original.toUpperCase().replace("-", ":");

        // 一致性种子
        long seed = getSeed() ^ normalized.hashCode();
        Random random = new Random(seed);

        String[] parts = normalized.split(":");

        // 脱敏后每段
        for (int i = preservePrefix; i < parts.length; i++) {
            int val = random.nextInt(256);
            parts[i] = String.format("%02X", val);
        }

        // 处理分隔符
        String sep = (outputSeparator != null) ? outputSeparator :
                (original.contains("-") ? "-" : ":");

        return String.join(sep, parts);
    }
}
