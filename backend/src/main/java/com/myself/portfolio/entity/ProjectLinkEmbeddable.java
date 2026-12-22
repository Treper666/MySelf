package com.myself.portfolio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ProjectLinkEmbeddable {

    @Column(length = 100)
    private String label;

    @Column(name = "link_url", length = 500)
    private String url;

    @Column(name = "link_type", length = 20)
    private String type;

    public ProjectLinkEmbeddable() {
    }

    public ProjectLinkEmbeddable(String label, String url, String type) {
        this.label = label;
        this.url = url;
        this.type = type;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}