package com.medflow.medflow_backend.repository;

import com.medflow.medflow_backend.dto.AppointmentIdempotencyKeyIndex;
import com.medflow.medflow_backend.model.Appointment;
import com.medflow.medflow_backend.model.model_status.AppointmentStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AppointmentRepository extends InMemoryRepository<Appointment,Long>{
    private ConcurrentHashMap<AppointmentIdempotencyKeyIndex, Appointment> idempotencyKeyIndex = new ConcurrentHashMap<>();
    public AppointmentRepository() {
        super();
    }

    @Override
    public void save(Appointment entity) {
        super.save(entity);
        AppointmentIdempotencyKeyIndex index = new AppointmentIdempotencyKeyIndex(entity.getPatientId(), entity.getIdempotencyKey());
        idempotencyKeyIndex.put(index, entity);
    }

    public Appointment findByPatientIdAndIdempotentKey(Long patientId, String idempotentKey){
        AppointmentIdempotencyKeyIndex index = new AppointmentIdempotencyKeyIndex(patientId, idempotentKey);
        return idempotencyKeyIndex.get(index);
    }

    public List<Appointment> findActiveByPatientId(Long patientId){
        return storage.values().stream()
                .filter(appointment -> appointment.getPatientId().equals(patientId) && appointment.isActive())
                .toList();
    }
    public List<Appointment> findActiveByDoctorIdOrStatusComplete(Long doctorId){
        return storage.values().stream()
                .filter(appointment -> appointment.getDoctorId().equals(doctorId))
                .filter(appointment -> appointment.isActive()||appointment.getStatus().equals(AppointmentStatus.COMPLETED))
                .toList();
    }
}
