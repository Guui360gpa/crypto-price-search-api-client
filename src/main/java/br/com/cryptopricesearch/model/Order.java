package br.com.cryptopricesearch.model;

public enum Order {
    MARKET_CAP_ASC("market_cap_asc"),
    MARKET_CAP_DESC("market_cap_desc"),
    VOLUME_ASC("volume_asc"),
    VOLUME_DESC("volume_desc"),
    ID_ASC("id_asc"),
    ID_DESC("id_desc");

    private final String value;

    Order(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
