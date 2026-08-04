package org.example.cache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.example.model.Result;

public class CacheService implements Cache {

    private final ConcurrentHashMap<String, Result> cache = new ConcurrentHashMap<>();

    @Override
    public Result get(String taskId) {

        return cache.get(taskId);
    }

    @Override
    public void put(String taskId, Result result) {

        cache.put(taskId, result);
    }

    @Override
    public boolean contains(String taskId) {

        return cache.containsKey(taskId);
    }

    @Override
    public Result computeIfAbsent(String taskId, Supplier<Result> supplier) {

        return cache.computeIfAbsent(taskId, id -> supplier.get());
    }
}
