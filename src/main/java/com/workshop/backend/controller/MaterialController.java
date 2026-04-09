package com.workshop.backend.controller;

import com.workshop.backend.dto.ApiResponse;
import com.workshop.backend.dto.MaterialDTO;
import com.workshop.backend.service.MaterialService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping("/workshop/{workshopId}")
    public ResponseEntity<ApiResponse<List<MaterialDTO>>> getByWorkshop(
            @PathVariable Long workshopId,
            @RequestParam(required = false) String type) {
        if (type != null) return ResponseEntity.ok(materialService.getMaterialsByType(workshopId, type));
        return ResponseEntity.ok(materialService.getMaterialsByWorkshop(workshopId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MaterialDTO>> add(@RequestBody MaterialDTO dto) {
        ApiResponse<MaterialDTO> res = materialService.addMaterial(dto);
        return res.isSuccess() ? ResponseEntity.status(201).body(res) : ResponseEntity.status(404).body(res);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<MaterialDTO>> update(@PathVariable Long id, @RequestBody MaterialDTO dto) {
        ApiResponse<MaterialDTO> res = materialService.updateMaterial(id, dto);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        ApiResponse<String> res = materialService.deleteMaterial(id);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }
}
