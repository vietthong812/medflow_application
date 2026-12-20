package com.medflow.medflow_backend.service.doctor;

import com.medflow.medflow_backend.cache.ThreadSafeLruCache;
import com.medflow.medflow_backend.dto.DoctorSearchCriteria;
import com.medflow.medflow_backend.dto.request.CreateDoctorRequest;
import com.medflow.medflow_backend.dto.response.DoctorOverviewResponse;
import com.medflow.medflow_backend.dto.response.DoctorSummaryResponse;
import com.medflow.medflow_backend.dto.response.PageResponse;
import com.medflow.medflow_backend.dto.response.ScheduleSlotResponse;
import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.exception.DuplicateResourceException;
import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Doctor;
import com.medflow.medflow_backend.model.Schedule;
import com.medflow.medflow_backend.model.Specialty;
import com.medflow.medflow_backend.model.model_status.UserStatus;
import com.medflow.medflow_backend.repository.DoctorRepository;
import com.medflow.medflow_backend.service.specialty.SpecialtyService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final SpecialtyService specialtyService;
    private final ThreadSafeLruCache<Long, DoctorSummaryResponse> doctorSummaryResponseCache;

    public DoctorService(DoctorRepository doctorRepository, SpecialtyService specialtyService,
                         ThreadSafeLruCache<Long, DoctorSummaryResponse> doctorSummaryResponseCache) {
        this.doctorRepository = doctorRepository;
        this.specialtyService = specialtyService;
        this.doctorSummaryResponseCache = doctorSummaryResponseCache;
    }

    public Doctor validateAndGetDoctorById(Long doctorId) {
        return doctorRepository.findById(doctorId).orElseThrow(() -> new EntityNotFoundException("Doctor with ID " + doctorId + " not found."));
    }

    public DoctorSummaryResponse createDoctor(CreateDoctorRequest request){
        Specialty specialty = specialtyService.validateAndGetSpecialtyById(request.specialtyId());
        if(!specialty.isActive()){
            throw new BusinessValidationException("Cannot assign an inactive specialty to a doctor.");
        }

        Doctor doctor = new Doctor(request.id(), request.email(), request.fullName(), request.phone(), specialty, request.licenseNumber(), request.title(), request.consultationFee(), request.yearsOfExperience(), request.roomNumber(), request.status());
        if(doctorRepository.existsById(doctor.getId())){
            throw new DuplicateResourceException("Doctor with ID " + doctor.getId() + " already exists.");
        }
        if(doctorRepository.existsByEmail(request.email())){
            throw new DuplicateResourceException("Doctor with email " + request.email() + " already exists.");
        }
        if(doctorRepository.existsByLicenseNumber(request.licenseNumber())){
            throw new DuplicateResourceException("Doctor with license number " + request.licenseNumber() + " already exists.");
        }
        doctorRepository.save(doctor);
        return new DoctorSummaryResponse(doctor.getId(), request.fullName(), request.title(), specialty.getName(), request.consultationFee(), request.yearsOfExperience(), request.roomNumber());
    }
    public void lockDoctor(Long doctorId){
        Doctor doctor = validateAndGetDoctorById(doctorId);
        doctor.setStatus(UserStatus.LOCKED);
        doctorSummaryResponseCache.evict(doctorId); // Evict the cache entry for this doctor
    }
    public DoctorSummaryResponse getDoctorSummaryCached(Long doctorId){
        DoctorSummaryResponse cachedResponse = doctorSummaryResponseCache.get(doctorId).orElse(null);
        if (cachedResponse != null) {
            System.out.println("[CACHE HIT] Doctor " + doctorId);
            return cachedResponse;
        }
        System.out.println("[CACHE MISS] Loading Doctor " + doctorId);
        Doctor doctor = validateAndGetDoctorById(doctorId);
        DoctorSummaryResponse response = new DoctorSummaryResponse(doctor.getId(),
                doctor.getFullName(),
                doctor.getTitle(),
                doctor.getSpecialty().getName(),
                doctor.getConsultationFee(),
                doctor.getYearsOfExperience(),
                doctor.getRoomNumber()
        );
        doctorSummaryResponseCache.put(doctorId, response);
        return response;
    }
    //----------- Search and Filter Methods -----------
    public PageResponse<DoctorSummaryResponse> searchDoctors(DoctorSearchCriteria criteria, int page, int size){
        List<DoctorSummaryResponse> filteredDoctors = doctorRepository.findAll().stream()
                .filter(doctor -> doctor.getSpecialty().isActive() && doctor.getStatus() == UserStatus.ACTIVE)
                .filter(doctor -> criteria.specialtyId() == null
                        || doctor.getSpecialty().getId().equals(criteria.specialtyId()))
                .filter(doctor -> {
                    if(criteria.keyword() != null){
                        return doctor.getFullName().toLowerCase().contains(criteria.keyword().toLowerCase())|| doctor.getSpecialty().getName().toLowerCase().contains(criteria.keyword().toLowerCase());
                    }
                    return true;
                })
                .filter(doctor -> {
                    if(criteria.maxFee() != null){
                        return doctor.getConsultationFee().compareTo(criteria.maxFee()) <= 0;
                    }
                    return true;
                })
                .sorted(getDoctorSorter(criteria.sortBy()))
                .map(doctor -> new DoctorSummaryResponse(doctor.getId(),
                        doctor.getFullName(),
                        doctor.getTitle(),
                        doctor.getSpecialty().getName(),
                        doctor.getConsultationFee(),
                        doctor.getYearsOfExperience(),
                        doctor.getRoomNumber()
                )).toList();
        int totalpages = (int) Math.ceil((double) filteredDoctors.size() / size);
        // Tính vị trí bắt đầu
        long offset = (long) page * size;

        // Pagination
        return new PageResponse<>(filteredDoctors.stream()
                .skip(offset)
                .limit(size)
                .toList(), page, size, filteredDoctors.size(), totalpages);
    }
    private Comparator<Doctor> getDoctorSorter(String sortBy) {
        if (sortBy != null) {
            if (sortBy.equalsIgnoreCase("fee_asc")) {
                return Comparator.comparing(Doctor::getConsultationFee)
                        .thenComparing(Doctor::getId);
            }
            if (sortBy.equalsIgnoreCase("exp_desc")) {
                return Comparator.comparing(Doctor::getYearsOfExperience)
                        .reversed()
                        .thenComparing(Doctor::getId);
            }
        }

        return Comparator.comparingLong(Doctor::getId);
    }
    //----------- End of Search and Filter Methods -----------
    public Doctor findDoctorByScheduleSlot(Schedule scheduleSlot){
        Doctor doctor = validateAndGetDoctorById(scheduleSlot.getDoctorId());
        if(doctor.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessValidationException("Doctor is not active");
        }
        return doctor;
    }
}
