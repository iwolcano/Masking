package com.nbpromax.masking.masker.simple;

import com.nbpromax.masking.annotation.MaskerType;
import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.core.AbstractMasker;

import java.util.Random;

/**
 * IPAddrMasker
 * - 支持 IPv4 和 IPv6
 * - 可保留前 N 段（IPv4、IPv6）
 * - IPv6 支持 :: 压缩表示
 * - 一致性脱敏
 */
@MaskerType(
        value = "ip",
        aliases = {"ipaddr", "ipaddress"},
        description = "IP地址脱敏器，支持IPv4和IPv6，可配置保留前N段"
)
public class IPAddrMasker extends AbstractMasker {

    public IPAddrMasker() {
        this(Configuration.newDefault());
    }

    public IPAddrMasker(Configuration configuration) {
        super(configuration);
    }

    @Override
    public String mask(String original) {
        if (original == null || original.isEmpty()) return null;

        long seed = getSeed() ^ original.hashCode();
        Random random = new Random(seed);

        if (original.contains(":")) { // IPv6
            int preservePrefix = configuration.getInt(MaskerConfKey.IPV6_PRESERVE_PREFIX, 2);
            return maskIPv6(original, preservePrefix, random);
        } else if (original.contains(".")) { // IPv4
            int preservePrefix = configuration.getInt(MaskerConfKey.IPV4_PRESERVE_PREFIX, 2);
            return maskIPv4(original, preservePrefix, random);
        } else {
            throw new IllegalArgumentException("Invalid IP address: " + original);
        }
    }

    /**
     * 脱敏 IPv4 地址，保留前 N 段
     */
    private String maskIPv4(String ip, int preservePrefix, Random random) {
        String[] parts = ip.split("\\.");
        for (int i = preservePrefix; i < 4; i++) {
            parts[i] = String.valueOf(random.nextInt(256));
        }
        return String.join(".", parts);
    }

    /**
     * 脱敏 IPv6 地址，保留前 N 段，并支持压缩
     */
    private String maskIPv6(String ip, int preservePrefix, Random random) {
        String[] parts = expandIPv6(ip);
        for (int i = preservePrefix; i < 8; i++) {
            parts[i] = String.format("%x", random.nextInt(0x10000));
        }
        String masked = String.join(":", parts);
        return compressIPv6(masked);
    }

    /**
     * 展开 IPv6 :: 缩写为完整 8 段
     */
    private String[] expandIPv6(String ip) {
        if (ip.contains("::")) {
            String[] sides = ip.split("::", -1);
            String[] left = sides[0].isEmpty() ? new String[0] : sides[0].split(":");
            String[] right = sides.length > 1 && !sides[1].isEmpty() ? sides[1].split(":") : new String[0];
            String[] result = new String[8];
            System.arraycopy(left, 0, result, 0, left.length);
            System.arraycopy(right, 0, result, 8 - right.length, right.length);
            for (int i = 0; i < 8; i++) if (result[i] == null) result[i] = "0";
            return result;
        } else {
            return ip.split(":");
        }
    }

    /**
     * 压缩连续 0 段为 ::
     */
    private String compressIPv6(String ip) {
        String[] parts = ip.split(":");
        int bestStart = -1, bestLen = 0;
        for (int i = 0; i < parts.length; ) {
            int j = i;
            while (j < parts.length && "0".equals(parts[j])) j++;
            if (j - i > bestLen) {
                bestLen = j - i;
                bestStart = i;
            }
            i = j + 1;
        }
        if (bestLen < 2) return ip;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bestStart; i++) sb.append(parts[i]).append(":");
        sb.append("::");
        for (int i = bestStart + bestLen; i < parts.length; i++) {
            if (i > bestStart + bestLen) sb.append(":");
            sb.append(parts[i]);
        }
        return sb.toString();
    }
}
