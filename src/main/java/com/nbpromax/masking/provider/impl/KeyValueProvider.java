package com.nbpromax.masking.provider.impl;

import com.nbpromax.masking.provider.DataProvider;

import java.util.*;
import java.util.function.Predicate;

public class KeyValueProvider implements DataProvider<Map<String, Object>> {

    private final List<Map<String, Object>> rows;
    private final String keyField;
    private final String valueField;

    public KeyValueProvider(List<Map<String, Object>> rows, String keyField, String valueField) {
        this.rows = rows == null ? Collections.emptyList() : Collections.unmodifiableList(rows);
        this.keyField = keyField;
        this.valueField = valueField;
    }

    @Override
    public List<Map<String, Object>> getAll() {
        return rows;
    }

    @Override
    public boolean isEmpty() {
        return rows.isEmpty();
    }

    @Override
    public int size() {
        return rows.size();
    }

    @Override
    public Optional<Map<String, Object>> getBySeed(long seed) {
        if (rows.isEmpty()) return Optional.empty();
        Random random = new Random(seed);
        return Optional.of(rows.get(random.nextInt(rows.size())));
    }

    @Override
    public Optional<Map<String, Object>> findFirst(Predicate<Map<String, Object>> predicate) {
        return rows.stream().filter(predicate).findFirst();
    }

    @Override
    public Optional<Map<String, Object>> getByIndex(int index) {
        if (index < 0 || index >= rows.size()) return Optional.empty();
        return Optional.of(rows.get(index));
    }
}
