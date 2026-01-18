package com.nbpromax.masking.core;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.config.MaskerConfKey;
import com.nbpromax.masking.contract.Masker;

import java.security.SecureRandom;

public abstract class AbstractMasker implements Masker {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    protected final Configuration configuration;

    public AbstractMasker() {
        this(Configuration.newDefault());
    }

    public AbstractMasker(Configuration configuration) {
        this.configuration = configuration;
    }

    /**
     * 获取 deterministic seed
     */
    public long getSeed() {
        Long configuredSeed = configuration.getLong(MaskerConfKey.MASKER_SEED);
        if (configuredSeed != null) return configuredSeed;

        byte[] bytes = new byte[8];
        SECURE_RANDOM.nextBytes(bytes);
        return bytesToLong(bytes);
    }

    private long bytesToLong(byte[] bytes) {
        long value = 0;
        for (int i = 0; i < 8; i++) {
            value = (value << 8) | (bytes[i] & 0xff);
        }
        return value;
    }
}
