package com.nbpromax.masking.core;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.provider.DataProvider;
import com.nbpromax.masking.provider.impl.IndexedProvider;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * KeyValueMasker
 * - 适用于存在 key/value 的映射数据脱敏
 * - 原值不存在时，基于 seed 一致性随机返回 provider 中一条
 */
public abstract class KeyValueMasker extends BaseDataMasker<Map<String, Object>> {

    protected KeyValueMasker(Configuration config, String resourceName) {
        super(config, resourceName);
    }

    protected abstract String keyField();

    protected abstract String valueField();

    @Override
    protected List<String> keys() {
        return Collections.emptyList();
    }

    @Override
    protected DataProvider<Map<String, Object>> createProvider(String resourcePath) {
        // 1. 读取原始数据
        List<Map<String, Object>> list = new ArrayList<>();
        List<String> keys = keys();
        if (keys == null || keys.isEmpty()) {
            list.addAll(loadMapListFromResource(resourcePath, null));
        } else {
            for (String key : keys) {
                list.addAll(loadMapListFromResource(resourcePath, key));
            }
        }

        // 2. 过滤不需要的行
        list = list.stream()
                .filter(this::filterRow)
                .collect(Collectors.toList());

        // 3. 构建索引
        Map<String, Function<Map<String, Object>, Object>> indexExtractors = new HashMap<>();
        indexExtractors.put("byKey", row -> row.get(keyField()));
        indexExtractors.put("byValue", row -> row.get(valueField()));

        // 4. 返回 IndexedProvider，泛型一致
        List<Map<String, Object>> finalList = list;
        return new IndexedProvider<Map<String, Object>>(
                configuration,
                resourcePath,
                row -> (Map<String, Object>) row,      // RowMapper: Map<String,Object> 原样返回
                indexExtractors
        ) {
            @Override
            public List<Map<String, Object>> getAll() {
                // 覆盖 getAll，直接返回已经加载好的 list
                return finalList;
            }
        };
    }


    /**
     * 将一行对象映射为输出字符串
     */
    @Override
    protected String mapItemToString(Map<String, Object> row) {
        return row.get(valueField()).toString();
    }

    /**
     * 根据 key 获取脱敏后的 key
     */
    public String maskKey(String rawKey) {
        long seed = getSeed() ^ (rawKey != null ? rawKey.hashCode() : 0L);
        return getProvider().getBySeed(seed)
                .map(r -> (String) r.get(keyField()))
                .orElseGet(() -> getRandomKeyBySeed(seed));
    }

    /**
     * 根据 value 获取脱敏后的 value
     */
    public String maskValue(String rawValue) {
        Map<String, Object> rawRow = getItemByValue(rawValue);
        long seed = getSeed() ^ (rawValue != null ? rawValue.hashCode() : 0L);

        if (rawRow == null) {
            return getRandomValueBySeed(seed);
        }

        String rawKey = (String) rawRow.get(keyField());
        String maskedKey = maskKey(rawKey);

        Map<String, Object> maskedRow = getItemByKey(maskedKey);
        return maskedRow != null ? mapItemToString(maskedRow) : getRandomValueBySeed(seed);
    }

    /**
     * 根据原始 key 获取整行对象
     */
    public Map<String, Object> getItemByKey(String rawKey) {
        if (rawKey == null) return null;
        if (getProvider() instanceof IndexedProvider) {
            return ((IndexedProvider<Map<String, Object>>) getProvider())
                    .queryByIndex("byKey", rawKey)
                    .map(list -> list.get(0)) // 取第一个匹配项
                    .orElse(null);
        } else {
            return getProvider().findFirst(r -> rawKey.equals(r.get(keyField()))).orElse(null);
        }
    }

    public Map<String, Object> getItemByValue(String rawValue) {
        if (rawValue == null) return null;
        if (getProvider() instanceof IndexedProvider) {
            return ((IndexedProvider<Map<String, Object>>) getProvider())
                    .queryByIndex("byValue", rawValue)
                    .map(list -> list.get(0))
                    .orElse(null);
        } else {
            return getProvider().findFirst(r -> rawValue.equals(r.get(valueField()))).orElse(null);
        }
    }


    /**
     * 脱敏后根据 key 获取整行对象
     */
    public Map<String, Object> maskItemByKey(String rawKey) {
        Map<String, Object> rawRow = getItemByKey(rawKey);
        long seed = getSeed() ^ (rawKey != null ? rawKey.hashCode() : 0L);

        if (rawRow == null) return getRandomItemBySeed(seed);

        String maskedKey = maskKey(rawRow.get(keyField()).toString());
        Map<String, Object> maskedRow = getItemByKey(maskedKey);
        return maskedRow != null ? maskedRow : getRandomItemBySeed(seed);
    }

    /**
     * 脱敏后根据 value 获取整行对象
     */
    public Map<String, Object> maskItemByValue(String rawValue) {
        Map<String, Object> rawRow = getItemByValue(rawValue);
        long seed = getSeed() ^ (rawValue != null ? rawValue.hashCode() : 0L);

        if (rawRow == null) return getRandomItemBySeed(seed);

        String maskedKey = maskKey(rawRow.get(keyField()).toString());
        Map<String, Object> maskedRow = getItemByKey(maskedKey);
        return maskedRow != null ? maskedRow : getRandomItemBySeed(seed);
    }

    /**
     * 根据 seed 获取 provider 中的 fallback 一行
     */
    protected Map<String, Object> getRandomItemBySeed(long seed) {
        return getProvider().getBySeed(seed).orElse(null);
    }

    protected String getRandomKeyBySeed(long seed) {
        Map<String, Object> row = getRandomItemBySeed(seed);
        return row != null ? (String) row.get(keyField()) : null;
    }

    protected String getRandomValueBySeed(long seed) {
        Map<String, Object> row = getRandomItemBySeed(seed);
        return row != null ? mapItemToString(row) : null;
    }

    /**
     * 重写 mask，保证与 mapItemToString 保持一致
     */
    @Override
    public String mask(String rawValue) {
        return maskValue(rawValue);
    }
}
