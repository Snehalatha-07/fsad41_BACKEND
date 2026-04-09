package com.workshop.backend.repository;

import com.workshop.backend.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    List<Material> findByWorkshopId(Long workshopId);
    List<Material> findByWorkshopIdAndType(Long workshopId, String type);
}
