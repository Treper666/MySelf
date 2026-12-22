package com.myself.portfolio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class HeroStatEmbeddable {

    @Column(name = "stat_value", length = 60)
    private String value;

    @Column(name = "stat_label", length = 120)
    private String label;

    public HeroStatEmbeddable() {
    }

    public HeroStatEmbeddable(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }
}