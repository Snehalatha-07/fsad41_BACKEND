package com.workshop.backend.controller;

import com.workshop.backend.dto.ApiResponse;
import com.workshop.backend.dto.RegistrationDTO;
import com.workshop.backend.service.RegistrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegistrationDTO>> register(
            @RequestParam Long userId, @RequestParam Long workshopId) {
        ApiResponse<RegistrationDTO> res = registrationService.registerForWorkshop(userId, workshopId);
        return res.isSuccess() ? ResponseEntity.status(201).body(res) : ResponseEntity.status(400).body(res);
    }

    @DeleteMapping("/cancel")
    public ResponseEntity<ApiResponse<String>> cancel(
            @RequestParam Long userId, @RequestParam Long workshopId) {
        ApiResponse<String> res = registrationService.cancelRegistration(userId, workshopId);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> remove(@PathVariable Long id) {
        ApiResponse<String> res = registrationService.removeRegistration(id);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<RegistrationDTO>>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(registrationService.getRegistrationsByUser(userId));
    }

    @GetMapping("/workshop/{workshopId}")
    public ResponseEntity<ApiResponse<List<RegistrationDTO>>> getByWorkshop(@PathVariable Long workshopId) {
        return ResponseEntity.ok(registrationService.getRegistrationsByWorkshop(workshopId));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RegistrationDTO>>> getAll() {
        return ResponseEntity.ok(registrationService.getAllRegistrations());
    }

    @GetMapping("/check")
    public ResponseEntity<ApiResponse<Boolean>> check(
            @RequestParam Long userId, @RequestParam Long workshopId) {
        return ResponseEntity.ok(registrationService.isUserRegistered(userId, workshopId));
    }

    @PatchMapping("/{id}/attendance")
    public ResponseEntity<ApiResponse<RegistrationDTO>> markAttendance(
            @PathVariable Long id, @RequestParam boolean attended) {
        ApiResponse<RegistrationDTO> res = registrationService.markAttendance(id, attended);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.status(404).body(res);
    }

    @GetMapping("/workshop/{workshopId}/stats")
    public ResponseEntity<ApiResponse<Map<String, Long>>> stats(@PathVariable Long workshopId) {
        return ResponseEntity.ok(registrationService.getAttendanceStats(workshopId));
    }
}
