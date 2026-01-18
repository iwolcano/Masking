package com.nbpromax.masking.provider;

import com.nbpromax.masking.config.Configuration;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 从 Configuration 的 listPath 加载 List<T> 的通用抽象类。
 * 负责：读取 Configuration -> RowMapper -> items 列表；并提供基于 seed 的选择。
 */
public abstract class AbstractListProvider<T> implements DataProvider<T> {

    protected final Configuration configuration;
    protected final String listPath;
    protected final RowMapper<T> mapper;

    private final AtomicReference<List<T>> itemsRef = new AtomicReference<>(Collections.emptyList());


    public AbstractListProvider(Configuration configuration, String listPath, RowMapper<T> mapper) {
        this.configuration = configuration;
        this.listPath = listPath;
        this.mapper = mapper;
        this.reload();
    }

    /**
     * 加载数据（带全局缓存）
     */
    protected void reload() {
        // 否则加载源数据
        List<Configuration> rows = configuration.getListConfiguration(listPath);
        if (rows == null || rows.isEmpty()) {
            List<T> empty = Collections.emptyList();
            itemsRef.set(empty);
            return;
        }

        List<T> list = rows.stream()
                .map(mapper::map)
                .filter(Objects::nonNull)
                .collect(Collectors.collectingAndThen(
                        Collectors.toList(),
                        Collections::unmodifiableList
                ));

        itemsRef.set(list);
    }

    public void refresh() {
        reload();
    }

    @Override
    public List<T> getAll() {
        return itemsRef.get();
    }

    @Override
    public boolean isEmpty() {
        return getAll().isEmpty();
    }

    @Override
    public int size() {
        return getAll().size();
    }

    @Override
    public Optional<T> getBySeed(long seed) {
        List<T> list = getAll();
        if (list.isEmpty()) return Optional.empty();
        Random rnd = new Random(seed);
        return Optional.ofNullable(list.get(rnd.nextInt(list.size())));
    }

    @Override
    public Optional<T> findFirst(Predicate<T> predicate) {
        return getAll().stream().filter(predicate).findFirst();
    }

    @Override
    public Optional<T> getByIndex(int index) {
        List<T> list = getAll();
        if (index < 0 || index >= list.size()) return Optional.empty();
        return Optional.ofNullable(list.get(index));
    }
}

