package com.myself.portfolio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class AboutFactEmbeddable {

    @Column(length = 80)
    private String label;

    @Column(name = "fact_value", length = 300)
    private String value;

    public AboutFactEmbeddable() {
    }

    public AboutFactEmbeddable(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}