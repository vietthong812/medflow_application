package com.medflow.medflow_backend.repository;

import com.medflow.medflow_backend.dto.DoctorDateKey;
import com.medflow.medflow_backend.model.Schedule;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ScheduleRepository extends InMemoryRepository<Schedule, Long> {
    Map<DoctorDateKey, ConcurrentHashMap<Long, Schedule>> scheduleByDoctorDateIndex = new ConcurrentHashMap<>();
    public ScheduleRepository() {
        super();
    }

    @Override
    public void save(Schedule entity) {
        super.save(entity);
        DoctorDateKey key = new DoctorDateKey(entity.getDoctorId(), entity.getWorkDate());
        ConcurrentHashMap<Long, Schedule> schedules = scheduleByDoctorDateIndex.computeIfAbsent(key, k -> new ConcurrentHashMap<>());
        schedules.put(entity.getId(), entity);
    }

    public List<Schedule> findByDoctorIdAndWorkDate(Long doctorId, LocalDate workDate){
        DoctorDateKey key = new DoctorDateKey(doctorId, workDate);
        ConcurrentHashMap<Long, Schedule> schedules = scheduleByDoctorDateIndex.get(key);
        return schedules != null ? List.copyOf(schedules.values()) : new ArrayList<>();
    }

}
