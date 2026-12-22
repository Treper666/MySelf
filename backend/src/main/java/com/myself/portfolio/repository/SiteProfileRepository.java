package com.myself.portfolio.repository;

import com.myself.portfolio.entity.SiteProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteProfileRepository extends JpaRepository<SiteProfile, Long> {

    Optional<SiteProfile> findFirstByOrderByIdAsc();
}