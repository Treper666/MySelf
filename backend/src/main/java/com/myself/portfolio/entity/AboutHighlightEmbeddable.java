package com.myself.portfolio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class AboutHighlightEmbeddable {

    @Column(length = 120)
    private String title;

    @Column(length = 500)
    private String description;

    public AboutHighlightEmbeddable() {
    }

    public AboutHighlightEmbeddable(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}