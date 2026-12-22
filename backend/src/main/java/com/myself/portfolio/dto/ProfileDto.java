package com.myself.portfolio.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ProfileDto(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Size(max = 16) String initials,
    @NotBlank @Size(max = 120) String role,
    @Size(max = 160) String focus,
    @Size(max = 120) String status,
    @Size(max = 120) String location,
    @Size(max = 160) String email,
    @Size(max = 300) String github,
    @Size(max = 500) String resumeUrl,
    @Size(max = 500) String avatarUrl,
    @Size(max = 2000) String heroTagline,
    @Valid List<HeroStatDto> heroStats,
    @Valid AboutDto about,
    @Valid List<SkillGroupDto> skills,
    @Valid List<ProjectDto> projects,
    @Valid List<TimelineItemDto> timeline,
    List<String> codeStack,
    @Size(max = 200) String codeNote
) {

    public record HeroStatDto(@Size(max = 60) String value, @Size(max = 120) String label) {
    }

    public record AboutDto(
        List<String> paragraphs,
        @Valid List<AboutHighlightDto> highlights,
        @Valid List<AboutFactDto> facts
    ) {
    }

    public record AboutHighlightDto(@Size(max = 120) String title, @Size(max = 500) String description) {
    }

    public record AboutFactDto(@Size(max = 80) String label, @Size(max = 300) String value) {
    }

    public record SkillGroupDto(
        @Size(max = 40) String icon,
        @Size(max = 120) String title,
        @Size(max = 500) String description,
        List<String> items
    ) {
    }

    public record ProjectDto(
        @Size(max = 16) String index,
        @Size(max = 120) String title,
        @Size(max = 200) String subtitle,
        @Size(max = 2000) String description,
        List<String> highlights,
        List<String> tech,
        @Valid List<ProjectLinkDto> links,
        @Size(max = 20) String tone,
        Boolean featured
    ) {
    }

    public record ProjectLinkDto(@Size(max = 100) String label, @Size(max = 500) String url, @Size(max = 20) String type) {
    }

    public record TimelineItemDto(
        @Size(max = 80) String period,
        @Size(max = 120) String title,
        @Size(max = 160) String org,
        @Size(max = 2000) String description,
        List<String> tags
    ) {
    }
}