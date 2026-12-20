package com.medflow.medflow_backend.service.reporting;

import com.medflow.medflow_backend.dto.DoctorRevenueSummary;
import com.medflow.medflow_backend.dto.RevenueReportSummary;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class AppointmentCsvReportService {
    private static final String[] SPECIALTIES = {
            "CARD", "DERM", "NEUR", "PEDI"
    };

    private static final String[] STATUSES = {
            "COMPLETED", "CANCELLED", "EXPIRED"
    };

    private static final Random RANDOM = new Random();

    public static void generateSampleCsv(
            Path filePath,
            int totalRows
    ) throws IOException {

        // Tạo thư mục cha nếu chưa tồn tại
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        // try-with-resources tự động đóng BufferedWriter
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8
        )) {

            // 1. Ghi header
            writer.write("doctorId,specialtyCode,feeAmount,status");
            writer.newLine();

            // 2. Sinh dữ liệu
            for (int i = 0; i < totalRows; i++) {

                int doctorId = RANDOM.nextInt(20) + 1;

                String specialtyCode =
                        SPECIALTIES[
                                RANDOM.nextInt(SPECIALTIES.length)
                                ];

                int feeAmount =
                        RANDOM.nextInt(250001) + 150000;

                String status =
                        STATUSES[
                                RANDOM.nextInt(STATUSES.length)
                                ];

                // 3. Ghi từng dòng CSV
                writer.write(
                        doctorId + ","
                                + specialtyCode + ","
                                + feeAmount + ","
                                + status
                );

                writer.newLine();
            }
        }
    }
    public static RevenueReportSummary analyzeCompletedRevenue(Path filePath)
            throws IOException {
        BigDecimal totalRevenue = BigDecimal.ZERO;
        Map<String, BigDecimal> revenueBySpecialty = new HashMap<>();
        Map<Integer, BigDecimal> revenueByDoctor = new HashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(
                filePath, StandardCharsets.UTF_8)) {
            reader.readLine(); // Bỏ qua header

            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",", -1);

                if (!"COMPLETED".equals(columns[3])) {
                    continue;
                }

                int doctorId = Integer.parseInt(columns[0]);
                String specialtyCode = columns[1];
                BigDecimal feeAmount = new BigDecimal(columns[2]);

                totalRevenue = totalRevenue.add(feeAmount);
                revenueBySpecialty.merge(specialtyCode, feeAmount, BigDecimal::add);
                revenueByDoctor.merge(doctorId, feeAmount, BigDecimal::add);
            }
        }

        Comparator<DoctorRevenueSummary> weakestFirst =
                Comparator.comparing(DoctorRevenueSummary::revenue)
                        .thenComparing(
                                DoctorRevenueSummary::doctorId,
                                Comparator.reverseOrder()
                        );
        PriorityQueue<DoctorRevenueSummary> topDoctors =
                new PriorityQueue<>(weakestFirst);

        for (Map.Entry<Integer, BigDecimal> entry : revenueByDoctor.entrySet()) {
            topDoctors.offer(new DoctorRevenueSummary(entry.getKey(), entry.getValue()));
            if (topDoctors.size() > 3) {
                topDoctors.poll();
            }
        }

        List<DoctorRevenueSummary> top3 = new ArrayList<>(topDoctors);
        top3.sort(
                Comparator.comparing(DoctorRevenueSummary::revenue)
                        .reversed()
                        .thenComparingInt(DoctorRevenueSummary::doctorId)
        );

        return new RevenueReportSummary(totalRevenue, revenueBySpecialty, top3);
    }
}
