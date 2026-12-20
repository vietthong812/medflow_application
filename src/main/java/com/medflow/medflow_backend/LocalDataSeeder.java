package com.medflow.medflow_backend;

import com.medflow.medflow_backend.dto.request.BookAppointmentRequest;
import com.medflow.medflow_backend.dto.request.CreateDoctorRequest;
import com.medflow.medflow_backend.dto.request.CreateSpecialtyRequest;
import com.medflow.medflow_backend.dto.request.GenerateScheduleRequest;
import com.medflow.medflow_backend.dto.response.ScheduleSlotResponse; // Đổi thành .response nếu bạn đã sửa typo package
import com.medflow.medflow_backend.model.Specialty;
import com.medflow.medflow_backend.model.model_status.UserStatus;
import com.medflow.medflow_backend.service.appointment.AppointmentBookingService;
import com.medflow.medflow_backend.service.doctor.DoctorService;
import com.medflow.medflow_backend.service.patient.PatientService;
import com.medflow.medflow_backend.service.schedule.ScheduleService;
import com.medflow.medflow_backend.service.specialty.SpecialtyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@Profile("local")
public class LocalDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LocalDataSeeder.class);

    private final SpecialtyService specialtyService;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final ScheduleService scheduleService;
    private final AppointmentBookingService appointmentBookingService;
    private final ApplicationContext applicationContext;

    public LocalDataSeeder(SpecialtyService specialtyService,
                           DoctorService doctorService,
                           PatientService patientService,
                           ScheduleService scheduleService,
                           AppointmentBookingService appointmentBookingService,
                           ApplicationContext applicationContext) {
        this.specialtyService = specialtyService;
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.scheduleService = scheduleService;
        this.appointmentBookingService = appointmentBookingService;
        this.applicationContext = applicationContext;
    }

    @Override
    public void run(String... args) {
        int capacity = applicationContext.getEnvironment()
                .getRequiredProperty("medflow.cache.doctor-capacity", Integer.class);
        log.info("=== [LOCAL SEEDER] Khoi tao du lieu test Giai doan 2 (Cache capacity = {}) ===", capacity);

        // 1. Chuyen khoa (1 active, 2 active, 3 inactive de test chan gan bac si & an khoi search)
        specialtyService.createSpecialty(new CreateSpecialtyRequest(1L, "CARD", "Tim mach", "Chuyen khoa tim mach", true));
        specialtyService.createSpecialty(new CreateSpecialtyRequest(2L, "DERM", "Da lieu", "Kham va dieu tri benh ly da lieu", true));
        specialtyService.createSpecialty(new CreateSpecialtyRequest(3L, "NEUR", "Than kinh", "Chuyen khoa tam ngung hoat dong", false));

        // 2. Bac si (3 ACTIVE da dang gia/kinh nghiem de test filter/sort/paging + 1 LOCKED)
        doctorService.createDoctor(new CreateDoctorRequest(
                1L, "bs.minh@medflow.vn", "Tran Van Minh", "0901000001",
                1L, "CCHN-TM-001", "BS.CKI", new BigDecimal("300000"), 12,
                "P.201", UserStatus.ACTIVE));

        doctorService.createDoctor(new CreateDoctorRequest(
                2L, "bs.lan@medflow.vn", "Nguyen Thi Lan", "0901000002",
                2L, "CCHN-DL-002", "ThS.BS", new BigDecimal("250000"), 8,
                "P.305", UserStatus.ACTIVE));

        doctorService.createDoctor(new CreateDoctorRequest(
                3L, "bs.nam@medflow.vn", "Le Hoang Nam", "0901000003",
                1L, "CCHN-TM-003", "BS.CKII", new BigDecimal("450000"), 18,
                "P.202", UserStatus.ACTIVE));

        doctorService.createDoctor(new CreateDoctorRequest(
                4L, "bs.hung@medflow.vn", "Le Quoc Hung", "0901000004",
                2L, "CCHN-DL-004", "BS", new BigDecimal("200000"), 4,
                "P.306", UserStatus.LOCKED));

        // 3. Benh nhan (2 ACTIVE, 1 LOCKED)
        patientService.createPatient(1L, "an.nguyen@gmail.com", "Nguyen Van An", "0912000001", UserStatus.ACTIVE);
        patientService.createPatient(2L, "binh.tran@gmail.com", "Tran Thi Binh", "0912000002", UserStatus.ACTIVE);
        patientService.createPatient(3L, "cuong.pham@gmail.com", "Pham Manh Cuong", "0912000003", UserStatus.LOCKED);

        // 4. Tao lich kham cho ngay mai va ngay kia
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        LocalDate dayAfterTomorrow = LocalDate.now().plusDays(2);

        // BS 1 (Ngay mai 08:00-10:00 -> 4 slot: 08:00, 08:30, 09:00, 09:30)
        List<ScheduleSlotResponse> bs1Slots = scheduleService.generateSchedules(
                new GenerateScheduleRequest(1L, tomorrow, LocalTime.of(8, 0), LocalTime.of(10, 0), 30));

        // BS 2 (Ngay mai 08:00-09:00 -> 2 slot: 08:00 [trung gio BS 1], 08:30)
        List<ScheduleSlotResponse> bs2Slots = scheduleService.generateSchedules(
                new GenerateScheduleRequest(2L, tomorrow, LocalTime.of(8, 0), LocalTime.of(9, 0), 30));

        // BS 3 (Ngay kia 09:00-10:30 -> 3 slot AVAILABLE)
        List<ScheduleSlotResponse> bs3Slots = scheduleService.generateSchedules(
                new GenerateScheduleRequest(3L, dayAfterTomorrow, LocalTime.of(9, 0), LocalTime.of(10, 30), 30));

        // 5. Tao san cac trang thai slot de test loi qua Postman:
        // - Patient 1 dat truoc slot 08:00 cua BS 1 -> Slot nay thanh HELD
        Long heldSlotId = bs1Slots.get(0).scheduleId();
        appointmentBookingService.bookAppointment(new BookAppointmentRequest(
                1L, heldSlotId, "Kham dau tuc nguc khi van dong manh"),"seed-idem-001");

        // - BS 1 khoa slot 08:30 -> Slot nay thanh BLOCKED
        Long blockedSlotId = bs1Slots.get(1).scheduleId();
        scheduleService.blockSchedule(blockedSlotId, 1L);

        Long availableBs1SlotId = bs1Slots.get(2).scheduleId(); // 09:00 AVAILABLE
        Long overlapBs2SlotId = bs2Slots.get(0).scheduleId();   // 08:00 AVAILABLE (trung gio voi heldSlotId cua Patient 1)

        // 6. Test nhanh cache
        doctorService.getDoctorSummaryCached(1L);
        doctorService.getDoctorSummaryCached(1L);

        log.info("=== [LOCAL SEEDER] SAN SANG TEST POSTMAN ===");
        log.info("-> Ngay kham mac dinh: tomorrow={}, dayAfter={}", tomorrow, dayAfterTomorrow);
        log.info("-> Doctors: 1,2,3 (ACTIVE), 4 (LOCKED) | Specialties: 1,2 (active), 3 (inactive)");
        log.info("-> Patients: 1,2 (ACTIVE), 3 (LOCKED)");
        log.info("-> Slot ID={} (BS 1, 08:00) dang HELD boi Patient 1 -> Dung test 409 Conflict", heldSlotId);
        log.info("-> Slot ID={} (BS 1, 08:30) dang BLOCKED -> Dung test 409 khi dat vao slot khoa", blockedSlotId);
        log.info("-> Slot ID={} (BS 1, 09:00) dang AVAILABLE -> Dung test 201 Created voi Patient 2", availableBs1SlotId);
        log.info("-> Slot ID={} (BS 2, 08:00) dang AVAILABLE -> Lay Patient 1 dat slot nay de test trung gio (422)", overlapBs2SlotId);
        log.info("-> BS 3 ngay {} co {} slot AVAILABLE -> Dung test /overview va /schedules", dayAfterTomorrow, bs3Slots.size());
    }
}