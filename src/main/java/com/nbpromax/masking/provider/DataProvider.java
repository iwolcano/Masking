package com.nbpromax.masking.provider;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface DataProvider<T> {
    List<T> getAll();

    boolean isEmpty();

    int size();

    /**
     * 基于 deterministic seed 选取一个元素（若 empty 返回 Optional.empty）
     */
    Optional<T> getBySeed(long seed);

    /**
     * 按谓词查找第一个匹配项（如按字段精确匹配），不存在返回 empty
     */
    Optional<T> findFirst(Predicate<T> predicate);

    /**
     * 根据索引（0..size-1）获取
     */
    Optional<T> getByIndex(int index);
}
