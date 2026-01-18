package com.nbpromax.masking.provider.impl;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.provider.AbstractListProvider;
import com.nbpromax.masking.provider.RowMapper;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * 在 AbstractListProvider 基础上增加索引支持。
 * 索引为 Map<indexKey, List<T>>，支持重复 key（例如多个同名）。
 */
public class IndexedProvider<T> extends AbstractListProvider<T> {

    // Map<indexName, Map<key, List<T>>>
    private final Map<String, Map<Object, List<T>>> indexes = new ConcurrentHashMap<>();

    /**
     * indexExtractors: Map<indexName, extractor>
     * extractor: T -> key (could be String, Integer, etc.)
     */
    public IndexedProvider(Configuration configuration,
                           String listPath,
                           RowMapper<T> mapper,
                           Map<String, Function<T, Object>> indexExtractors) {
        super(configuration, listPath, mapper);
        // 构建索引
        if (indexExtractors != null) {
            indexExtractors.forEach(this::buildIndex);
        }
    }

    /**
     * 依据 extractor 构建单个索引
     */
    public void buildIndex(String indexName, Function<T, Object> extractor) {
        Map<Object, List<T>> map = new ConcurrentHashMap<>();
        for (T item : getAll()) {
            Object key = extractor.apply(item);
            if (key != null) {
                map.computeIfAbsent(key, k -> Collections.synchronizedList(new ArrayList<>()))
                        .add(item);
            }
        }
        // 将每个 list 变为不可变列表拷贝，避免外部修改
        map.replaceAll((k, v) -> Collections.unmodifiableList(new ArrayList<>(v)));
        indexes.put(indexName, map);
    }

    public Optional<List<T>> queryByIndex(String indexName, Object key) {
        Map<Object, List<T>> m = indexes.get(indexName);
        if (m == null) return Optional.empty();
        List<T> list = m.get(key);
        return list == null ? Optional.empty() : Optional.of(list);
    }

    /**
     * 刷新时也需要重建索引
     */
    @Override
    public void refresh() {
        super.refresh();
    }
}
