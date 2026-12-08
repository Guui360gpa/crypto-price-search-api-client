package br.com.cryptopricesearch.model;

public enum Interval {
    HOURLY("hourly"),
    DAILY("daily");

    private final String value;

    Interval(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
