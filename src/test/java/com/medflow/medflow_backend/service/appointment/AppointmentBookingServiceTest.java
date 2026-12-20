package com.medflow.medflow_backend.service.appointment;

import com.medflow.medflow_backend.cache.ThreadSafeLruCache;
import com.medflow.medflow_backend.config.MedFlowProperties;
import com.medflow.medflow_backend.dto.request.BookAppointmentRequest;
import com.medflow.medflow_backend.dto.response.BookingResult;
import com.medflow.medflow_backend.exception.BusinessValidationException;
import com.medflow.medflow_backend.exception.SlotUnavailableException;
import com.medflow.medflow_backend.model.Doctor;
import com.medflow.medflow_backend.model.Patient;
import com.medflow.medflow_backend.model.Schedule;
import com.medflow.medflow_backend.model.Specialty;
import com.medflow.medflow_backend.model.model_status.ScheduleStatus;
import com.medflow.medflow_backend.model.model_status.UserStatus;
import com.medflow.medflow_backend.repository.AppointmentRepository;
import com.medflow.medflow_backend.repository.DoctorRepository;
import com.medflow.medflow_backend.repository.PatientRepository;
import com.medflow.medflow_backend.repository.ScheduleRepository;
import com.medflow.medflow_backend.repository.SpecialtyRepository;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import com.medflow.medflow_backend.service.patient.PatientService;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import com.medflow.medflow_backend.service.specialty.SpecialtyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentBookingServiceTest {
    private AppointmentRepository appointmentRepository;
    private ScheduleRepository scheduleRepository;
    private AppointmentService appointmentService;
    private AppointmentBookingService bookingService;
    private LocalDate workDate;

    @BeforeEach
    void setUp() {
        appointmentRepository = new AppointmentRepository();
        scheduleRepository = new ScheduleRepository();
        SpecialtyRepository specialtyRepository = new SpecialtyRepository();
        DoctorRepository doctorRepository = new DoctorRepository();
        PatientRepository patientRepository = new PatientRepository();
        Specialty specialty = new Specialty(10L, "CARD", "Cardiology", "Heart care", true);
        specialtyRepository.save(specialty);
        Doctor doctor = new Doctor(20L, "doctor@test.com", "Dr Test", "0900000001", specialty,
                "LIC-20", "MD", new BigDecimal("250000"), 8, "R20", UserStatus.ACTIVE);
        doctorRepository.save(doctor);
        patientRepository.save(new Patient(30L, "patient@test.com", "Patient Test", UserStatus.ACTIVE, "0900000002"));
        patientRepository.save(new Patient(31L, "patient2@test.com", "Patient Two", UserStatus.ACTIVE, "0900000003"));

        MedFlowProperties properties = new MedFlowProperties(
                new MedFlowProperties.Booking(10, 30, 2, 32),
                new MedFlowProperties.Cache(16));
        DoctorService doctorService = new DoctorService(doctorRepository,
                new SpecialtyService(specialtyRepository), new ThreadSafeLruCache<>(16));
        ScheduleService scheduleService = new ScheduleService(scheduleRepository, doctorService, properties);
        appointmentService = new AppointmentService(appointmentRepository);
        bookingService = new AppointmentBookingService(appointmentRepository, properties,
                new PatientService(patientRepository), scheduleService, doctorService, appointmentService);
        workDate = LocalDate.now().plusDays(2);
    }

    @Test
    void createsAppointmentAndHoldsSlot() {
        saveSchedule(100L, LocalTime.of(10, 0), LocalTime.of(10, 30), ScheduleStatus.AVAILABLE);

        BookingResult result = bookingService.bookAppointment(
                new BookAppointmentRequest(30L, 100L, "Routine heart check"), "idem-create-1");

        assertTrue(result.newlyCreated());
        assertEquals("Patient Test", result.appointment().patientName());
        assertEquals("Dr Test", result.appointment().doctorName());
        assertEquals(ScheduleStatus.HELD, scheduleRepository.findById(100L).orElseThrow().getStatus());
        assertNotNull(scheduleRepository.findById(100L).orElseThrow().getHeldUntil());
        assertEquals(1, scheduleRepository.findById(100L).orElseThrow().getVersion());
        assertEquals(1, appointmentRepository.findActiveByPatientId(30L).size());
    }

    @Test
    void samePatientAndIdempotencyKeyReturnsExistingBooking() {
        saveSchedule(101L, LocalTime.of(11, 0), LocalTime.of(11, 30), ScheduleStatus.AVAILABLE);
        BookAppointmentRequest request = new BookAppointmentRequest(30L, 101L, "Routine heart check");

        BookingResult first = bookingService.bookAppointment(request, "idem-retry-1");
        BookingResult retry = bookingService.bookAppointment(request, "idem-retry-1");

        assertTrue(first.newlyCreated());
        assertFalse(retry.newlyCreated());
        assertEquals(first.appointment().appointmentCode(), retry.appointment().appointmentCode());
        assertEquals(1, appointmentRepository.findActiveByPatientId(30L).size());
    }

    @Test
    void rejectsAnotherBookingForHeldSlot() {
        saveSchedule(102L, LocalTime.of(12, 0), LocalTime.of(12, 30), ScheduleStatus.HELD);

        assertThrows(SlotUnavailableException.class, () -> bookingService.bookAppointment(
                new BookAppointmentRequest(31L, 102L, "Routine heart check"), "idem-held-1"));

        assertTrue(appointmentRepository.findActiveByPatientId(31L).isEmpty());
    }

    @Test
    void rejectsOverlappingAppointmentForSamePatient() {
        Schedule existingSlot = saveSchedule(103L, LocalTime.of(13, 0), LocalTime.of(13, 30), ScheduleStatus.AVAILABLE);
        Schedule overlappingSlot = saveSchedule(104L, LocalTime.of(13, 15), LocalTime.of(13, 45), ScheduleStatus.AVAILABLE);
        Doctor doctor = new Doctor(20L, "doctor@test.com", "Dr Test", "0900000001",
                new Specialty(10L, "CARD", "Cardiology", "Heart care", true), "LIC-20", "MD",
                new BigDecimal("250000"), 8, "R20", UserStatus.ACTIVE);
        appointmentService.createAppointment(30L, doctor, existingSlot, "Existing visit", "idem-existing");

        assertThrows(BusinessValidationException.class, () -> bookingService.bookAppointment(
                new BookAppointmentRequest(30L, overlappingSlot.getId(), "Another heart check"), "idem-overlap-1"));
        assertEquals(ScheduleStatus.AVAILABLE, scheduleRepository.findById(104L).orElseThrow().getStatus());
    }

    private Schedule saveSchedule(Long id, LocalTime start, LocalTime end, ScheduleStatus status) {
        Schedule schedule = new Schedule(id, 20L, workDate, start, end, status, null, 0);
        scheduleRepository.save(schedule);
        return schedule;
    }
}
