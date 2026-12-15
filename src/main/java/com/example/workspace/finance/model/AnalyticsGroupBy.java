package com.example.workspace.finance.model;

import lombok.Getter;

@Getter
public enum AnalyticsGroupBy {

    DAY("day"),
    MONTH("month");

    private final String name;

    AnalyticsGroupBy(String name) {
        this.name = name;
    }

}
