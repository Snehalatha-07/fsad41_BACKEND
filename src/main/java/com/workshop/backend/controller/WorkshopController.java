package com.workshop.backend.controller;

import com.workshop.backend.dto.*;
import com.workshop.backend.service.WorkshopService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {

    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkshopDTO>>> getAllWorkshops(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        if (category != null || level != null || status != null || search != null) {
            return ResponseEntity.ok(workshopService.getFilteredWorkshops(category, level, status, search));
        }
        return ResponseEntity.ok(workshopService.getAllWorkshops());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkshopDTO>> getById(@PathVariable Long id) {
        ApiResponse<WorkshopDTO> res = workshopService.getWorkshopById(id);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<WorkshopDTO>>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(workshopService.getWorkshopsByStatus(status));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WorkshopDTO>> create(@Valid @RequestBody WorkshopRequest request) {
        return ResponseEntity.status(201).body(workshopService.createWorkshop(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkshopDTO>> update(@PathVariable Long id, @Valid @RequestBody WorkshopRequest request) {
        ApiResponse<WorkshopDTO> res = workshopService.updateWorkshop(id, request);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        ApiResponse<String> res = workshopService.deleteWorkshop(id);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }
}
