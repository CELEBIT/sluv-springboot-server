package com.sluv.api.migration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class JavaLombokMessage {
    private final String name;
    private final int count;
}
