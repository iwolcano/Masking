package com.nbpromax.masking.core;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.exception.MaskingException;
import com.nbpromax.masking.provider.DataProvider;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 基础脱敏类
 * 支持按 resourceFileName 创建 Provider，并利用全局缓存避免重复加载。
 *
 * @param <T> 数据类型
 */
public abstract class BaseDataMasker<T> extends AbstractMasker {

    private static final Map<String, Object> CACHE = new ConcurrentHashMap<>();
    private final String resourcePath;
    private volatile DataProvider<T> provider;

    protected BaseDataMasker(Configuration configuration, String resourceFileName) {
        super(configuration);
        this.resourcePath = configuration.getString(
                "masker.baseDataPath",
                "basedata/" + resourceFileName + ".json"
        );
    }

    protected abstract List<String> keys();

    protected boolean filterRow(Map<String, Object> row) {
        return true;
    }

    protected abstract DataProvider<T> createProvider(String resourcePath);

    protected abstract String mapItemToString(T item);

    protected DataProvider<T> getProvider() {
        if (provider == null) {
            synchronized (this) {
                if (provider == null) {
                    provider = createProvider(resourcePath);
                }
            }
        }
        return provider;
    }


    @Override
    public String mask(String rawValue) {
        long deterministicSeed = getSeed() ^ (rawValue != null ? rawValue.hashCode() : 0L);
        return getProvider().getBySeed(deterministicSeed)
                .map(this::mapItemToString)
                .orElse(null);
    }


    // ---------------- 缓存加载方法 ----------------

    @SuppressWarnings("unchecked")
    protected List<String> loadListFromResource(String resourcePath, String key) {
        String cacheKey = resourcePath + ":" + key;
        return (List<String>) CACHE.computeIfAbsent(cacheKey, k -> {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
                if (is == null) throw new MaskingException("Resource not found: " + resourcePath);

                Configuration conf = Configuration.from(is);
                List<Object> rawList = conf.getList(key, Collections.emptyList());
                return rawList.stream().map(Object::toString).collect(Collectors.toList());
            } catch (IOException e) {
                throw new MaskingException("Failed to load base data: " + resourcePath, e);
            }
        });
    }

    @SuppressWarnings("unchecked")
    protected List<Map<String, Object>> loadMapListFromResource(String resourcePath, String key) {
        String cacheKey = resourcePath + ":" + (key == null ? "" : key);
        return (List<Map<String, Object>>) CACHE.computeIfAbsent(cacheKey, k -> {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
                if (is == null) throw new MaskingException("Resource not found: " + resourcePath);

                Configuration conf = Configuration.from(is);
                List<Object> rawList = key == null ? conf.getList("", Collections.emptyList())
                        : conf.getList(key, Collections.emptyList());

                return rawList.stream()
                        .map(o -> (Map<String, Object>) o)
                        .collect(Collectors.toList());
            } catch (IOException e) {
                throw new MaskingException("Failed to load base data: " + resourcePath, e);
            }
        });
    }


}

