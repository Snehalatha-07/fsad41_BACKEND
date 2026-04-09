package com.workshop.backend.repository;

import com.workshop.backend.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByUserId(Long userId);
    List<Registration> findByWorkshopId(Long workshopId);
    Optional<Registration> findByUserIdAndWorkshopId(Long userId, Long workshopId);
    boolean existsByUserIdAndWorkshopId(Long userId, Long workshopId);
    long countByWorkshopId(Long workshopId);
    long countByWorkshopIdAndAttendedTrue(Long workshopId);
}
