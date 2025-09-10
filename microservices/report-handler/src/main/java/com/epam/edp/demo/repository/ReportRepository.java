package com.epam.edp.demo.repository;

import com.epam.edp.demo.entity.Report;

import java.util.List;
import java.util.Optional;

public interface ReportRepository {
    void saveReport(Report newReport);
    Optional<Report> getReportByWorkoutId(String workoutId);
    List<Report> getAllReports();
    void updateReport(Report report);
}
