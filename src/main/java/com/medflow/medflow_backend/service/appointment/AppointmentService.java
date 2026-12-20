package com.medflow.medflow_backend.service.appointment;

import com.medflow.medflow_backend.model.Appointment;
import com.medflow.medflow_backend.model.Doctor;
import com.medflow.medflow_backend.model.Schedule;
import com.medflow.medflow_backend.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final AtomicLong appointmentIdGenerator = new AtomicLong(1L);

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }
    public List<Appointment> findActiveByDoctorIdOrStatusComplete(Long doctorId){
        return appointmentRepository.findActiveByDoctorIdOrStatusComplete(doctorId);
    }
    public Appointment createAppointment(Long patientId, Doctor doctor, Schedule scheduleSlot, String reason, String idempotencyKey){
        long id = appointmentIdGenerator.getAndIncrement();
        String datePart = scheduleSlot.getWorkDate().toString().replace("-", ""); // VD: 20260515
        String appointmentCode = String.format("APT-%s-%04d", datePart, id);      // VD: APT-20260515-0001
        Appointment appointment = new Appointment(id, appointmentCode, patientId, doctor.getId(), scheduleSlot.getId(), doctor.getConsultationFee(), reason, idempotencyKey);
        appointmentRepository.save(appointment);
        return appointment;
    }
}
