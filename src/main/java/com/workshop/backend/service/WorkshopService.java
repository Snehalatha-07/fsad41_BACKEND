package com.workshop.backend.service;

import com.workshop.backend.dto.*;
import com.workshop.backend.model.Material;
import com.workshop.backend.model.Workshop;
import com.workshop.backend.repository.MaterialRepository;
import com.workshop.backend.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkshopService {

    private final WorkshopRepository workshopRepository;
    private final MaterialRepository materialRepository;

    public WorkshopService(WorkshopRepository workshopRepository, MaterialRepository materialRepository) {
        this.workshopRepository = workshopRepository;
        this.materialRepository = materialRepository;
    }

    public ApiResponse<List<WorkshopDTO>> getAllWorkshops() {
        List<WorkshopDTO> list = workshopRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
        return ApiResponse.success("Workshops fetched", list);
    }

    public ApiResponse<List<WorkshopDTO>> getFilteredWorkshops(String category, String level, String status, String search) {
        Workshop.Status statusEnum = null;
        if (status != null && !status.isEmpty()) {
            try {
                statusEnum = Workshop.Status.valueOf(status);
            } catch (IllegalArgumentException e) {
                return ApiResponse.error("Invalid status value: " + status);
            }
        }
        List<WorkshopDTO> list = workshopRepository.findByFilters(category, level, status, statusEnum, search)
                .stream().map(this::toDTO).collect(Collectors.toList());
        return ApiResponse.success("Filtered workshops fetched", list);
    }

    public ApiResponse<WorkshopDTO> getWorkshopById(Long id) {
        return workshopRepository.findById(id)
                .map(w -> ApiResponse.success("Workshop found", toDTO(w)))
                .orElse(ApiResponse.error("Workshop not found"));
    }

    public ApiResponse<WorkshopDTO> createWorkshop(WorkshopRequest request) {
        Workshop workshop = new Workshop();
        workshop.setTitle(request.getTitle());
        workshop.setDescription(request.getDescription());
        workshop.setCategory(request.getCategory());
        workshop.setLevel(request.getLevel());
        workshop.setInstructor(request.getInstructor());
        workshop.setDate(LocalDate.parse(request.getDate()));
        workshop.setTime(request.getTime());
        workshop.setDuration(request.getDuration());
        workshop.setLocation(request.getLocation());
        workshop.setCapacity(request.getCapacity());
        workshop.setEnrolled(0);
        workshop.setStatus(Workshop.Status.valueOf(request.getStatus()));
        workshop.setImageUrl(request.getImageUrl());
        Workshop saved = workshopRepository.save(workshop);
        return ApiResponse.success("Workshop created", toDTO(saved));
    }

    public ApiResponse<WorkshopDTO> updateWorkshop(Long id, WorkshopRequest request) {
        return workshopRepository.findById(id).map(workshop -> {
            workshop.setTitle(request.getTitle());
            workshop.setDescription(request.getDescription());
            workshop.setCategory(request.getCategory());
            workshop.setLevel(request.getLevel());
            workshop.setInstructor(request.getInstructor());
            workshop.setDate(LocalDate.parse(request.getDate()));
            workshop.setTime(request.getTime());
            workshop.setDuration(request.getDuration());
            workshop.setLocation(request.getLocation());
            workshop.setCapacity(request.getCapacity());
            workshop.setStatus(Workshop.Status.valueOf(request.getStatus()));
            workshop.setImageUrl(request.getImageUrl());
            return ApiResponse.success("Workshop updated", toDTO(workshopRepository.save(workshop)));
        }).orElse(ApiResponse.error("Workshop not found"));
    }

    public ApiResponse<String> deleteWorkshop(Long id) {
        if (!workshopRepository.existsById(id)) return ApiResponse.error("Workshop not found");
        workshopRepository.deleteById(id);
        return ApiResponse.success("Workshop deleted", null);
    }

    public ApiResponse<List<WorkshopDTO>> getWorkshopsByStatus(String status) {
        try {
            List<WorkshopDTO> list = workshopRepository.findByStatus(Workshop.Status.valueOf(status))
                    .stream().map(this::toDTO).collect(Collectors.toList());
            return ApiResponse.success("Workshops fetched", list);
        } catch (IllegalArgumentException e) {
            return ApiResponse.error("Invalid status: " + status);
        }
    }

    public WorkshopDTO toDTO(Workshop w) {
        WorkshopDTO dto = new WorkshopDTO();
        dto.setId(w.getId());
        dto.setTitle(w.getTitle());
        dto.setDescription(w.getDescription());
        dto.setCategory(w.getCategory());
        dto.setLevel(w.getLevel());
        dto.setInstructor(w.getInstructor());
        dto.setDate(w.getDate() != null ? w.getDate().toString() : null);
        dto.setTime(w.getTime());
        dto.setDuration(w.getDuration());
        dto.setLocation(w.getLocation());
        dto.setCapacity(w.getCapacity());
        dto.setEnrolled(w.getEnrolled());
        dto.setStatus(w.getStatus().name());
        dto.setImageUrl(w.getImageUrl());
        List<MaterialDTO> materials = materialRepository.findByWorkshopId(w.getId())
                .stream().map(this::toMaterialDTO).collect(Collectors.toList());
        dto.setMaterials(materials);
        return dto;
    }

    public MaterialDTO toMaterialDTO(Material m) {
        MaterialDTO dto = new MaterialDTO();
        dto.setId(m.getId());
        dto.setName(m.getName());
        dto.setDescription(m.getDescription());
        dto.setType(m.getType());
        dto.setUrl(m.getUrl());
        dto.setWorkshopId(m.getWorkshop().getId());
        return dto;
    }
}
