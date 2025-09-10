package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.SqsReportBody;
import com.epam.edp.demo.entity.Report;
import com.google.gson.Gson;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class MessageProcessor {

    private final ReportService reportService;
    private final Gson gson;

    public MessageProcessor(ReportService reportService, Gson gson) {
        this.reportService = reportService;
        this.gson = gson;
    }

    public void processMessage(String messageBody) {
        SqsReportBody sqsReport = gson.fromJson(messageBody, SqsReportBody.class);

        Report report = reportService.getReportByWorkoutId(sqsReport.getWorkoutId()).orElse(null);
        if (report == null) {
            report = new Report();
            report.setReportId(UUID.randomUUID().toString());
            report.setReportDate(LocalDate.now().toString());
            report.setCoach(sqsReport.getCoach());
            report.setEmail(sqsReport.getEmail());
            report.setWorkoutId(sqsReport.getWorkoutId());
            report.setWorkoutType(sqsReport.getWorkoutType());
            report.setWorkoutDate(sqsReport.getWorkoutDate());
            report.setWorkoutCount(sqsReport.getWorkoutCount());
            report.setWorkoutCapacity(sqsReport.getWorkoutCapacity());
            report.setAttendanceCount(sqsReport.getAttendanceCount());
            report.setLocation(sqsReport.getLocation());
            if (sqsReport.getFeedbackRating() != null) {
                report.setFeedback(sqsReport.getFeedbackRating());
            }

            reportService.saveReport(report);
        } else {
            report.setReportDate(LocalDate.now().toString());
            if (sqsReport.getFeedbackRating() != null) {
                report.setFeedback(sqsReport.getFeedbackRating());
            }
            reportService.updateReport(report);
        }
    }
}