package com.school.userservice.repository;

import com.school.userservice.entity.ResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface ResetOtpRepository extends JpaRepository<ResetOtp, Long> {

    Optional<ResetOtp> findByEmail(String email);

    @Modifying
    @Transactional
    void deleteByEmail(String email);
}
