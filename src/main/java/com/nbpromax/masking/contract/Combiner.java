package com.nbpromax.masking.contract;

import java.util.List;

public interface Combiner {
    String combine(List<String> maskedParts);
}
