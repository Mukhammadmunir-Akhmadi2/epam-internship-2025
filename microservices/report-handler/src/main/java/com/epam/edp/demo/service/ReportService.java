package com.epam.edp.demo.service;

import com.epam.edp.demo.entity.Report;
import com.epam.edp.demo.repository.ReportRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public Optional<Report> getReportByWorkoutId(String workoutId) {
        return reportRepository.getReportByWorkoutId(workoutId);
    }

    public List<Report> getAllReports() {
        return reportRepository.getAllReports();
    }

    public void saveReport(Report report) {
        reportRepository.saveReport(report);
    }

    public void updateReport(Report report) {
        reportRepository.updateReport(report);
    }
}