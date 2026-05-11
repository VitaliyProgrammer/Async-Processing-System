package org.example.cache;

import java.util.function.Supplier;
import org.example.model.Result;

public interface Cache {

    Result get(String taskId);

    void put(String taskId, Result result);

    boolean contains(String taskId);

    Result computeIfAbsent(String taskId, Supplier<Result> supplier);
}
