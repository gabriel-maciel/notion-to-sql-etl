package com.gm.notionsqletl.etl;

import java.util.List;

public abstract class EtlPipeline<I, O> {

    public final int run() {
        List<I> raw = extract();
        List<O> transformed = transform(raw);
        return load(transformed);
    }

    protected abstract List<I> extract();
    protected abstract List<O> transform(List<I> input);
    protected abstract int load(List<O> input);
}
