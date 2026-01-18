package com.nbpromax.masking.contract;

public interface Masker {
    String mask(String rawValue);

    default String getName() {
        return this.getClass().getSimpleName().toLowerCase();
    }
}
