package com.medflow.medflow_backend.service.doctor;

import com.medflow.medflow_backend.cache.ThreadSafeLruCache;
import com.medflow.medflow_backend.dto.DoctorSearchCriteria;
import com.medflow.medflow_backend.dto.response.DoctorSummaryResponse;
import com.medflow.medflow_backend.exception.EntityNotFoundException;
import com.medflow.medflow_backend.model.Specialty;
import com.medflow.medflow_backend.model.model_status.UserStatus;
import com.medflow.medflow_backend.repository.DoctorRepository;
import com.medflow.medflow_backend.repository.SpecialtyRepository;
import com.medflow.medflow_backend.service.specialty.SpecialtyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class DoctorServiceTest {
    private DoctorService doctorService;
    private DoctorRepository doctorRepository;
    private ThreadSafeLruCache<Long, DoctorSummaryResponse> cache;

    @BeforeEach
    void setUp() {
        SpecialtyRepository specialtyRepository = new SpecialtyRepository();
        specialtyRepository.save(new Specialty(1L, "CARD", "Cardiology", "Heart care", true));
        Specialty specialtyThatWillBeDeactivated = new Specialty(2L, "DERM", "Dermatology", "Skin care", true);
        specialtyRepository.save(specialtyThatWillBeDeactivated);
        doctorRepository = new DoctorRepository();
        cache = new ThreadSafeLruCache<>(8);
        doctorService = new DoctorService(doctorRepository, new SpecialtyService(specialtyRepository), cache);

        doctorService.createDoctor(10L, "one@test.com", "Doctor One", "0900000010", 1L,
                "LIC-10", "MD", new BigDecimal("300000"), 12, "R10", UserStatus.ACTIVE);
        doctorService.createDoctor(11L, "two@test.com", "Doctor Two", "0900000011", 1L,
                "LIC-11", "MD", new BigDecimal("200000"), 5, "R11", UserStatus.ACTIVE);
        doctorService.createDoctor(12L, "locked@test.com", "Locked Doctor", "0900000012", 1L,
                "LIC-12", "MD", new BigDecimal("100000"), 3, "R12", UserStatus.LOCKED);
        doctorService.createDoctor(13L, "inactive-specialty@test.com", "Inactive Specialty Doctor", "0900000013", 2L,
                "LIC-13", "MD", new BigDecimal("150000"), 7, "R13", UserStatus.ACTIVE);
        specialtyThatWillBeDeactivated.setActive(false);
    }

    @Test
    void filtersSortsAndPaginatesActiveDoctors() {
        var result = doctorService.searchDoctors(
                new DoctorSearchCriteria(1L, null, null, "exp_desc"), 0, 1);

        assertEquals(1, result.content().size());
        assertEquals(10L, result.content().get(0).id());
        assertEquals(2, result.totalElements());
        assertEquals(2, result.totalPages());
        assertEquals(0, result.page());
        assertEquals(1, result.size());
    }

    @Test
    void filtersByKeywordAndMaximumFeeAndSortsByFee() {
        var result = doctorService.searchDoctors(
                new DoctorSearchCriteria(1L, "doctor", new BigDecimal("250000"), "fee_asc"), 0, 10);

        assertEquals(1, result.totalElements());
        assertEquals(11L, result.content().get(0).id());
    }

    @Test
    void missingDoctorThrowsNotFound() {
        assertThrows(EntityNotFoundException.class, () -> doctorService.validateAndGetDoctorById(999L));
    }

    @Test
    void cachedDoctorSummaryIsReusedAndLockEvictsCache() {
        doctorService.getDoctorSummaryCached(10L);
        doctorService.getDoctorSummaryCached(10L);
        assertEquals(1, cache.getHitCount());
        assertEquals(1, cache.getMissCount());

        doctorService.lockDoctor(10L);

        assertEquals(0, cache.size());
        assertEquals(UserStatus.LOCKED, doctorRepository.findById(10L).orElseThrow().getStatus());
    }
}

