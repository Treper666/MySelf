package com.myself.portfolio.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "site_profile")
public class SiteProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 16)
    private String initials;

    @Column(nullable = false, length = 120)
    private String role;

    @Column(length = 160)
    private String focus;

    @Column(length = 120)
    private String status;

    @Column(length = 120)
    private String location;

    @Column(length = 160)
    private String email;

    @Column(length = 300)
    private String github;

    @Column(length = 500)
    private String resumeUrl;

    @Column(length = 500)
    private String avatarUrl;

    @Column(columnDefinition = "TEXT")
    private String heroTagline;

    @Column(length = 200)
    private String codeNote;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "profile_hero_stat", joinColumns = @JoinColumn(name = "profile_id"))
    @OrderColumn(name = "sort_order")
    private List<HeroStatEmbeddable> heroStats = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "profile_code_stack", joinColumns = @JoinColumn(name = "profile_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "tech_name", length = 80)
    private List<String> codeStack = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "profile_about_paragraph", joinColumns = @JoinColumn(name = "profile_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "content", columnDefinition = "TEXT")
    private List<String> aboutParagraphs = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "profile_about_highlight", joinColumns = @JoinColumn(name = "profile_id"))
    @OrderColumn(name = "sort_order")
    private List<AboutHighlightEmbeddable> aboutHighlights = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "profile_about_fact", joinColumns = @JoinColumn(name = "profile_id"))
    @OrderColumn(name = "sort_order")
    private List<AboutFactEmbeddable> aboutFacts = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    private List<SkillGroup> skills = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    private List<Project> projects = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = jakarta.persistence.CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sortOrder ASC")
    private List<TimelineItem> timeline = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInitials() {
        return initials;
    }

    public void setInitials(String initials) {
        this.initials = initials;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getFocus() {
        return focus;
    }

    public void setFocus(String focus) {
        this.focus = focus;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGithub() {
        return github;
    }

    public void setGithub(String github) {
        this.github = github;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getHeroTagline() {
        return heroTagline;
    }

    public void setHeroTagline(String heroTagline) {
        this.heroTagline = heroTagline;
    }

    public String getCodeNote() {
        return codeNote;
    }

    public void setCodeNote(String codeNote) {
        this.codeNote = codeNote;
    }

    public List<HeroStatEmbeddable> getHeroStats() {
        return heroStats;
    }

    public void setHeroStats(List<HeroStatEmbeddable> heroStats) {
        this.heroStats = heroStats;
    }

    public List<String> getCodeStack() {
        return codeStack;
    }

    public void setCodeStack(List<String> codeStack) {
        this.codeStack = codeStack;
    }

    public List<String> getAboutParagraphs() {
        return aboutParagraphs;
    }

    public void setAboutParagraphs(List<String> aboutParagraphs) {
        this.aboutParagraphs = aboutParagraphs;
    }

    public List<AboutHighlightEmbeddable> getAboutHighlights() {
        return aboutHighlights;
    }

    public void setAboutHighlights(List<AboutHighlightEmbeddable> aboutHighlights) {
        this.aboutHighlights = aboutHighlights;
    }

    public List<AboutFactEmbeddable> getAboutFacts() {
        return aboutFacts;
    }

    public void setAboutFacts(List<AboutFactEmbeddable> aboutFacts) {
        this.aboutFacts = aboutFacts;
    }

    public List<SkillGroup> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillGroup> skills) {
        this.skills = skills;
    }

    public List<Project> getProjects() {
        return projects;
    }

    public void setProjects(List<Project> projects) {
        this.projects = projects;
    }

    public List<TimelineItem> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<TimelineItem> timeline) {
        this.timeline = timeline;
    }
}