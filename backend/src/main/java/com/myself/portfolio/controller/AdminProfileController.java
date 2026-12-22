package com.myself.portfolio.controller;

import com.myself.portfolio.dto.ProfileDto;
import com.myself.portfolio.dto.UploadResponse;
import com.myself.portfolio.service.FileStorageService;
import com.myself.portfolio.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
public class AdminProfileController {

    private final ProfileService profileService;
    private final FileStorageService fileStorageService;

    public AdminProfileController(ProfileService profileService, FileStorageService fileStorageService) {
        this.profileService = profileService;
        this.fileStorageService = fileStorageService;
    }

    @PutMapping("/profile")
    public ProfileDto updateProfile(@Valid @RequestBody ProfileDto profile) {
        return profileService.updateProfile(profile);
    }

    @PostMapping("/upload")
    public UploadResponse upload(
        @RequestParam("file") MultipartFile file,
        @RequestParam(defaultValue = "image") String type
    ) {
        return fileStorageService.store(file, type);
    }
}