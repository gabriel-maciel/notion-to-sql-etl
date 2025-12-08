package com.gm.notionsqletl.etl.strategy;

public interface MappingStrategy<I, O> {
    O map(I input);
}
