package com.medflow.medflow_backend.config;

import com.medflow.medflow_backend.cache.ThreadSafeLruCache;
import com.medflow.medflow_backend.dto.response.DoctorSummaryResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    private final MedFlowProperties medFlowProperties;

    public AppConfig(MedFlowProperties medFlowProperties) {
        this.medFlowProperties = medFlowProperties;
    }

    @Bean
    public ThreadSafeLruCache<Long, DoctorSummaryResponse> threadSafeLruCache() {
        return new ThreadSafeLruCache<>(medFlowProperties.cache().doctorCapacity());
    }
}
