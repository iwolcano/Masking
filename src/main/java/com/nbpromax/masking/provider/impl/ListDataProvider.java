package com.nbpromax.masking.provider.impl;

import com.nbpromax.masking.provider.DataProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class ListDataProvider<T> implements DataProvider<T> {

    private final List<T> items;

    public ListDataProvider(List<T> items) {
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
    }

    public static void main(String[] args) {

    }

    @Override
    public List<T> getAll() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public Optional<T> getBySeed(long seed) {
        if (items.isEmpty()) return Optional.empty();
        int index = (int) (Math.abs(seed) % items.size());
        return Optional.of(items.get(index));
    }

    @Override
    public Optional<T> findFirst(Predicate<T> predicate) {
        return items.stream().filter(predicate).findFirst();
    }

    @Override
    public Optional<T> getByIndex(int index) {
        if (index < 0 || index >= items.size()) return Optional.empty();
        return Optional.of(items.get(index));
    }
}

