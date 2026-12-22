package com.myself.portfolio.mapper;

import com.myself.portfolio.dto.ProfileDto;
import com.myself.portfolio.entity.AboutFactEmbeddable;
import com.myself.portfolio.entity.AboutHighlightEmbeddable;
import com.myself.portfolio.entity.HeroStatEmbeddable;
import com.myself.portfolio.entity.Project;
import com.myself.portfolio.entity.ProjectLinkEmbeddable;
import com.myself.portfolio.entity.SiteProfile;
import com.myself.portfolio.entity.SkillGroup;
import com.myself.portfolio.entity.TimelineItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ProfileMapper {

    private ProfileMapper() {
    }

    public static ProfileDto toDto(SiteProfile profile) {
        List<ProfileDto.HeroStatDto> heroStats = profile.getHeroStats().stream()
            .filter(Objects::nonNull)
            .map(stat -> new ProfileDto.HeroStatDto(stat.getValue(), stat.getLabel()))
            .toList();

        ProfileDto.AboutDto about = new ProfileDto.AboutDto(
            List.copyOf(profile.getAboutParagraphs()),
            profile.getAboutHighlights().stream()
                .filter(Objects::nonNull)
                .map(item -> new ProfileDto.AboutHighlightDto(item.getTitle(), item.getDescription()))
                .toList(),
            profile.getAboutFacts().stream()
                .filter(Objects::nonNull)
                .map(item -> new ProfileDto.AboutFactDto(item.getLabel(), item.getValue()))
                .toList()
        );

        List<ProfileDto.SkillGroupDto> skills = profile.getSkills().stream()
            .map(group -> new ProfileDto.SkillGroupDto(
                group.getIcon(),
                group.getTitle(),
                group.getDescription(),
                List.copyOf(group.getItems())
            ))
            .toList();

        List<ProfileDto.ProjectDto> projects = profile.getProjects().stream()
            .map(project -> new ProfileDto.ProjectDto(
                project.getProjectIndex(),
                project.getTitle(),
                project.getSubtitle(),
                project.getDescription(),
                List.copyOf(project.getHighlights()),
                List.copyOf(project.getTech()),
                project.getLinks().stream()
                    .filter(Objects::nonNull)
                    .map(link -> new ProfileDto.ProjectLinkDto(link.getLabel(), link.getUrl(), link.getType()))
                    .toList(),
                project.getTone(),
                project.isFeatured()
            ))
            .toList();

        List<ProfileDto.TimelineItemDto> timeline = profile.getTimeline().stream()
            .map(item -> new ProfileDto.TimelineItemDto(
                item.getPeriod(),
                item.getTitle(),
                item.getOrg(),
                item.getDescription(),
                List.copyOf(item.getTags())
            ))
            .toList();

        return new ProfileDto(
            profile.getName(),
            profile.getInitials(),
            profile.getRole(),
            profile.getFocus(),
            profile.getStatus(),
            profile.getLocation(),
            profile.getEmail(),
            profile.getGithub(),
            profile.getResumeUrl(),
            profile.getAvatarUrl(),
            profile.getHeroTagline(),
            heroStats,
            about,
            skills,
            projects,
            timeline,
            List.copyOf(profile.getCodeStack()),
            profile.getCodeNote()
        );
    }

    public static SiteProfile toEntity(ProfileDto dto) {
        SiteProfile entity = new SiteProfile();
        apply(entity, dto);
        return entity;
    }

    public static void apply(SiteProfile entity, ProfileDto dto) {
        entity.setName(safe(dto.name()));
        entity.setInitials(safe(dto.initials()));
        entity.setRole(safe(dto.role()));
        entity.setFocus(safe(dto.focus()));
        entity.setStatus(safe(dto.status()));
        entity.setLocation(safe(dto.location()));
        entity.setEmail(safe(dto.email()));
        entity.setGithub(safe(dto.github()));
        entity.setResumeUrl(safe(dto.resumeUrl()));
        entity.setAvatarUrl(safe(dto.avatarUrl()));
        entity.setHeroTagline(safe(dto.heroTagline()));
        entity.setCodeNote(safe(dto.codeNote()));

        entity.getHeroStats().clear();
        if (dto.heroStats() != null) {
            dto.heroStats().stream()
                .filter(Objects::nonNull)
                .forEach(stat -> entity.getHeroStats().add(new HeroStatEmbeddable(safe(stat.value()), safe(stat.label()))));
        }

        entity.getCodeStack().clear();
        if (dto.codeStack() != null) {
            entity.getCodeStack().addAll(cleanStrings(dto.codeStack()));
        }

        entity.getAboutParagraphs().clear();
        entity.getAboutHighlights().clear();
        entity.getAboutFacts().clear();
        if (dto.about() != null) {
            if (dto.about().paragraphs() != null) {
                entity.getAboutParagraphs().addAll(cleanStrings(dto.about().paragraphs()));
            }
            if (dto.about().highlights() != null) {
                dto.about().highlights().stream()
                    .filter(Objects::nonNull)
                    .forEach(item -> entity.getAboutHighlights().add(
                        new AboutHighlightEmbeddable(safe(item.title()), safe(item.description()))
                    ));
            }
            if (dto.about().facts() != null) {
                dto.about().facts().stream()
                    .filter(Objects::nonNull)
                    .forEach(item -> entity.getAboutFacts().add(
                        new AboutFactEmbeddable(safe(item.label()), safe(item.value()))
                    ));
            }
        }

        entity.getSkills().clear();
        if (dto.skills() != null) {
            int index = 0;
            for (ProfileDto.SkillGroupDto group : dto.skills()) {
                if (group == null) {
                    continue;
                }
                SkillGroup skillGroup = new SkillGroup();
                skillGroup.setProfile(entity);
                skillGroup.setIcon(defaultIfBlank(group.icon(), "server"));
                skillGroup.setTitle(safe(group.title()));
                skillGroup.setDescription(safe(group.description()));
                skillGroup.setSortOrder(index++);
                skillGroup.setItems(new ArrayList<>(cleanStrings(group.items())));
                entity.getSkills().add(skillGroup);
            }
        }

        entity.getProjects().clear();
        if (dto.projects() != null) {
            int index = 0;
            for (ProfileDto.ProjectDto item : dto.projects()) {
                if (item == null) {
                    continue;
                }
                Project project = new Project();
                project.setProfile(entity);
                project.setProjectIndex(defaultIfBlank(item.index(), String.format("%02d", index + 1)));
                project.setTitle(safe(item.title()));
                project.setSubtitle(safe(item.subtitle()));
                project.setDescription(safe(item.description()));
                project.setTone(defaultIfBlank(item.tone(), "cyan"));
                project.setFeatured(Boolean.TRUE.equals(item.featured()));
                project.setSortOrder(index++);
                project.setHighlights(new ArrayList<>(cleanStrings(item.highlights())));
                project.setTech(new ArrayList<>(cleanStrings(item.tech())));
                List<ProjectLinkEmbeddable> links = new ArrayList<>();
                if (item.links() != null) {
                    for (ProfileDto.ProjectLinkDto link : item.links()) {
                        if (link == null) {
                            continue;
                        }
                        links.add(new ProjectLinkEmbeddable(
                            safe(link.label()),
                            safe(link.url()),
                            defaultIfBlank(link.type(), "code")
                        ));
                    }
                }
                project.setLinks(links);
                entity.getProjects().add(project);
            }
        }

        entity.getTimeline().clear();
        if (dto.timeline() != null) {
            int index = 0;
            for (ProfileDto.TimelineItemDto item : dto.timeline()) {
                if (item == null) {
                    continue;
                }
                TimelineItem timelineItem = new TimelineItem();
                timelineItem.setProfile(entity);
                timelineItem.setPeriod(safe(item.period()));
                timelineItem.setTitle(safe(item.title()));
                timelineItem.setOrg(safe(item.org()));
                timelineItem.setDescription(safe(item.description()));
                timelineItem.setSortOrder(index++);
                timelineItem.setTags(new ArrayList<>(cleanStrings(item.tags())));
                entity.getTimeline().add(timelineItem);
            }
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static List<String> cleanStrings(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(value -> !value.isEmpty())
            .toList();
    }
}