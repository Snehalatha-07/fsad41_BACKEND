package com.workshop.backend.service;

import com.workshop.backend.dto.ApiResponse;
import com.workshop.backend.dto.MaterialDTO;
import com.workshop.backend.model.Material;
import com.workshop.backend.repository.MaterialRepository;
import com.workshop.backend.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final WorkshopRepository workshopRepository;

    public MaterialService(MaterialRepository materialRepository, WorkshopRepository workshopRepository) {
        this.materialRepository = materialRepository;
        this.workshopRepository = workshopRepository;
    }

    public ApiResponse<List<MaterialDTO>> getMaterialsByWorkshop(Long workshopId) {
        return ApiResponse.success("Fetched", materialRepository.findByWorkshopId(workshopId)
                .stream().map(this::toDTO).collect(Collectors.toList()));
    }

    public ApiResponse<List<MaterialDTO>> getMaterialsByType(Long workshopId, String type) {
        return ApiResponse.success("Fetched", materialRepository.findByWorkshopIdAndType(workshopId, type)
                .stream().map(this::toDTO).collect(Collectors.toList()));
    }

    public ApiResponse<MaterialDTO> addMaterial(MaterialDTO dto) {
        return workshopRepository.findById(dto.getWorkshopId()).map(workshop -> {
            Material m = new Material();
            m.setName(dto.getName());
            m.setDescription(dto.getDescription());
            m.setType(dto.getType());
            m.setUrl(dto.getUrl());
            m.setWorkshop(workshop);
            return ApiResponse.success("Material added", toDTO(materialRepository.save(m)));
        }).orElse(ApiResponse.error("Workshop not found"));
    }

    public ApiResponse<MaterialDTO> updateMaterial(Long id, MaterialDTO dto) {
        return materialRepository.findById(id).map(m -> {
            m.setName(dto.getName());
            m.setDescription(dto.getDescription());
            m.setType(dto.getType());
            m.setUrl(dto.getUrl());
            return ApiResponse.success("Material updated", toDTO(materialRepository.save(m)));
        }).orElse(ApiResponse.error("Material not found"));
    }

    public ApiResponse<String> deleteMaterial(Long id) {
        if (!materialRepository.existsById(id)) return ApiResponse.error("Material not found");
        materialRepository.deleteById(id);
        return ApiResponse.success("Material deleted", null);
    }

    public MaterialDTO toDTO(Material m) {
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
