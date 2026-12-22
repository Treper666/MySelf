package com.myself.portfolio.service;

import com.myself.portfolio.dto.ProfileDto;
import com.myself.portfolio.entity.SiteProfile;
import com.myself.portfolio.exception.ApiException;
import com.myself.portfolio.mapper.ProfileMapper;
import com.myself.portfolio.repository.SiteProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final SiteProfileRepository siteProfileRepository;

    public ProfileService(SiteProfileRepository siteProfileRepository) {
        this.siteProfileRepository = siteProfileRepository;
    }

    @Transactional(readOnly = true)
    public ProfileDto getProfile() {
        SiteProfile profile = siteProfileRepository.findFirstByOrderByIdAsc()
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "个人资料尚未初始化"));
        return ProfileMapper.toDto(profile);
    }

    @Transactional
    public ProfileDto updateProfile(ProfileDto dto) {
        SiteProfile profile = siteProfileRepository.findFirstByOrderByIdAsc().orElseGet(SiteProfile::new);
        ProfileMapper.apply(profile, dto);
        SiteProfile saved = siteProfileRepository.saveAndFlush(profile);
        return ProfileMapper.toDto(saved);
    }

    @Transactional
    public void seedIfEmpty(ProfileDto seed) {
        if (siteProfileRepository.count() == 0) {
            siteProfileRepository.saveAndFlush(ProfileMapper.toEntity(seed));
        }
    }
}