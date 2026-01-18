package com.nbpromax.masking.provider;

import com.nbpromax.masking.config.Configuration;

/**
 * 将 Configuration 行对象映射为 T 的接口
 */
@FunctionalInterface
public interface RowMapper<T> {
    T map(Configuration row);
}
