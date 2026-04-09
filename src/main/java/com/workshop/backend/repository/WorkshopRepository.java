package com.workshop.backend.repository;

import com.workshop.backend.model.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    List<Workshop> findByStatus(Workshop.Status status);

    @Query("SELECT w FROM Workshop w WHERE " +
           "(:category IS NULL OR w.category = :category) AND " +
           "(:level IS NULL OR w.level = :level) AND " +
           "(:status IS NULL OR w.status = :statusEnum) AND " +
           "(:search IS NULL OR LOWER(w.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(w.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Workshop> findByFilters(@Param("category") String category,
                                  @Param("level") String level,
                                  @Param("status") String status,
                                  @Param("statusEnum") Workshop.Status statusEnum,
                                  @Param("search") String search);
}
