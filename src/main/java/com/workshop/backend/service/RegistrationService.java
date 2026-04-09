package com.workshop.backend.service;

import com.workshop.backend.dto.ApiResponse;
import com.workshop.backend.dto.RegistrationDTO;
import com.workshop.backend.model.Registration;
import com.workshop.backend.model.User;
import com.workshop.backend.model.Workshop;
import com.workshop.backend.repository.RegistrationRepository;
import com.workshop.backend.repository.UserRepository;
import com.workshop.backend.repository.WorkshopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final WorkshopRepository workshopRepository;
    private final UserRepository userRepository;

    public RegistrationService(RegistrationRepository registrationRepository,
                               WorkshopRepository workshopRepository,
                               UserRepository userRepository) {
        this.registrationRepository = registrationRepository;
        this.workshopRepository = workshopRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ApiResponse<RegistrationDTO> registerForWorkshop(Long userId, Long workshopId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return ApiResponse.error("User not found");

        Workshop workshop = workshopRepository.findById(workshopId).orElse(null);
        if (workshop == null) return ApiResponse.error("Workshop not found");

        if (registrationRepository.existsByUserIdAndWorkshopId(userId, workshopId))
            return ApiResponse.error("Already registered for this workshop");

        if (workshop.getEnrolled() >= workshop.getCapacity())
            return ApiResponse.error("Workshop is full");

        if (workshop.getStatus() == Workshop.Status.completed || workshop.getStatus() == Workshop.Status.cancelled)
            return ApiResponse.error("Cannot register for a " + workshop.getStatus().name() + " workshop");

        Registration reg = new Registration();
        reg.setUser(user);
        reg.setWorkshop(workshop);
        reg.setAttended(false);
        Registration saved = registrationRepository.save(reg);

        workshop.setEnrolled(workshop.getEnrolled() + 1);
        workshopRepository.save(workshop);

        return ApiResponse.success("Successfully registered", toDTO(saved));
    }

    @Transactional
    public ApiResponse<String> cancelRegistration(Long userId, Long workshopId) {
        Registration reg = registrationRepository.findByUserIdAndWorkshopId(userId, workshopId).orElse(null);
        if (reg == null) return ApiResponse.error("Registration not found");
        Workshop workshop = reg.getWorkshop();
        registrationRepository.delete(reg);
        if (workshop.getEnrolled() > 0) {
            workshop.setEnrolled(workshop.getEnrolled() - 1);
            workshopRepository.save(workshop);
        }
        return ApiResponse.success("Registration cancelled", null);
    }

    @Transactional
    public ApiResponse<String> removeRegistration(Long registrationId) {
        Registration reg = registrationRepository.findById(registrationId).orElse(null);
        if (reg == null) return ApiResponse.error("Registration not found");
        Workshop workshop = reg.getWorkshop();
        registrationRepository.delete(reg);
        if (workshop.getEnrolled() > 0) {
            workshop.setEnrolled(workshop.getEnrolled() - 1);
            workshopRepository.save(workshop);
        }
        return ApiResponse.success("Registration removed", null);
    }

    public ApiResponse<List<RegistrationDTO>> getRegistrationsByUser(Long userId) {
        return ApiResponse.success("Fetched", registrationRepository.findByUserId(userId)
                .stream().map(this::toDTO).collect(Collectors.toList()));
    }

    public ApiResponse<List<RegistrationDTO>> getRegistrationsByWorkshop(Long workshopId) {
        return ApiResponse.success("Fetched", registrationRepository.findByWorkshopId(workshopId)
                .stream().map(this::toDTO).collect(Collectors.toList()));
    }

    public ApiResponse<List<RegistrationDTO>> getAllRegistrations() {
        return ApiResponse.success("Fetched", registrationRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList()));
    }

    public ApiResponse<Boolean> isUserRegistered(Long userId, Long workshopId) {
        return ApiResponse.success("Checked", registrationRepository.existsByUserIdAndWorkshopId(userId, workshopId));
    }

    @Transactional
    public ApiResponse<RegistrationDTO> markAttendance(Long registrationId, boolean attended) {
        return registrationRepository.findById(registrationId).map(reg -> {
            reg.setAttended(attended);
            return ApiResponse.success("Attendance updated", toDTO(registrationRepository.save(reg)));
        }).orElse(ApiResponse.error("Registration not found"));
    }

    public ApiResponse<Map<String, Long>> getAttendanceStats(Long workshopId) {
        long total = registrationRepository.countByWorkshopId(workshopId);
        long attended = registrationRepository.countByWorkshopIdAndAttendedTrue(workshopId);
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("attended", attended);
        stats.put("absent", total - attended);
        return ApiResponse.success("Stats fetched", stats);
    }

    public RegistrationDTO toDTO(Registration r) {
        RegistrationDTO dto = new RegistrationDTO();
        dto.setId(r.getId());
        dto.setUserId(r.getUser().getId());
        dto.setUserName(r.getUser().getName());
        dto.setUserEmail(r.getUser().getEmail());
        dto.setWorkshopId(r.getWorkshop().getId());
        dto.setWorkshopTitle(r.getWorkshop().getTitle());
        dto.setRegisteredAt(r.getRegisteredAt() != null ? r.getRegisteredAt().toString() : null);
        dto.setAttended(r.isAttended());
        return dto;
    }
}
