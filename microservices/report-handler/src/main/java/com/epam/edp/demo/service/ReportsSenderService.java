package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.CoachReport;
import com.epam.edp.demo.dto.GymReport;
import com.epam.edp.demo.entity.Report;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Service
public class ReportsSenderService {

    private static final Logger logger = LoggerFactory.getLogger(ReportsSenderService.class);

    private final ReportService reportService;
    private final GymReportAggregatorService gymAggregator;
    private final CoachReportAggregatorService coachAggregator;
    private final AmazonSESService sesService;

    private String gymReportFilePath;
    private String coachReportFilePath;

    @Autowired
    public ReportsSenderService(ReportService reportService,
                                GymReportAggregatorService gymAggregator,
                                CoachReportAggregatorService coachAggregator,
                                AmazonSESService sesService) {
        this.reportService = reportService;
        this.gymAggregator = gymAggregator;
        this.coachAggregator = coachAggregator;
        this.sesService = sesService;
    }
    @Scheduled(cron = "0 0 12 * * MON")
    public void generateAndSendReports() {
        try {
            logger.info("Starting report generation...");
            generateReports();
            logger.info("Reports generated successfully. Sending emails...");
            sesService.sendMessage(gymReportFilePath, coachReportFilePath);
            logger.info("Emails sent successfully.");
        } catch (Exception e) {
            logger.error("Error during report generation or email sending", e);
        }
    }

    private void generateReports() throws IOException, MessagingException {
        LocalDate reportEndDate = LocalDate.now();
        LocalDate reportStartDate = reportEndDate.minusWeeks(1);

        LocalDate previousWeekEnd = reportStartDate.minusDays(1);
        LocalDate previousWeekStart = previousWeekEnd.minusWeeks(1);

        List<Report> reports = reportService.getAllReports().stream()
                .filter(report -> {
                    LocalDate reportDate = LocalDate.parse(report.getWorkoutDate());
                    return !reportDate.isBefore(reportStartDate) && !reportDate.isAfter(reportEndDate);
                }).toList();

        List<Report> previousWeekReports = reportService.getAllReports().stream()
                .filter(report -> {
                    LocalDate reportDate = LocalDate.parse(report.getWorkoutDate());
                    return !reportDate.isBefore(previousWeekStart) && !reportDate.isAfter(previousWeekEnd);
                }).toList();

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

        List<GymReport> gymReports = gymAggregator.processAggregate(reports, previousWeekReports);
        List<CoachReport> coachReports = coachAggregator.processAggregate(reports, previousWeekReports);


        gymAggregator.storeLatestReports(gymReports);
        coachAggregator.storeLatestReports(coachReports);

        generateGymReport(gymReports, timestamp, reportStartDate, reportEndDate);
        generateCoachReport(coachReports, timestamp, reportStartDate, reportEndDate);
    }

    private void generateGymReport(List<GymReport> reports, String timestamp, LocalDate startDate, LocalDate endDate) {
        gymReportFilePath = "/tmp/gym_report_" + timestamp + ".csv";

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(gymReportFilePath), StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader(
                     "Gym locations", "Workout type", "Report period start", "Report period end",
                     "Workouts lead within reporting period", "Clients' attendance rate % (to estimated quantity)",
                     "Delta of clients attendance to previous period in %", "Average Feedback (1 to 5)",
                     "Minimum Feedback (1 to 5)", "Delta of Minimum Feedback to previous period in %"))) {

            for (GymReport report : reports) {
                csvPrinter.printRecord(
                        report.getGymLocation(),
                        report.getWorkoutType(),
                        startDate.toString(),
                        endDate.toString(),
                        report.getWorkoutsLead(),
                        report.getAttendanceRate(),
                        report.getAttendanceDelta(),
                        report.getAverageFeedback(),
                        report.getMinimumFeedback(),
                        report.getDeltaMinimumFeedback()
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Error generating gym report CSV", e);
        }
    }

    private void generateCoachReport(List<CoachReport> reports, String timestamp, LocalDate startDate, LocalDate endDate) {
        coachReportFilePath = "/tmp/coach_report_" + timestamp + ".csv";

        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(coachReportFilePath), StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.withHeader(
                     "Gym locations", "Coach name", "Coach e-mail", "Report period start", "Report period end",
                     "Workouts lead by coach", "Delta of Coach workouts lead to previous period in %",
                     "Average Feedback per Coach (1 to 5)", "Minimum Feedback for Coach (1 to 5)",
                     "Delta of Minimum Feedback per Coach to previous period in %"))) {

            for (CoachReport report : reports) {
                csvPrinter.printRecord(
                        report.getGymLocation(),
                        report.getCoach(),
                        report.getEmail(),
                        startDate.toString(),
                        endDate.toString(),
                        report.getWorkoutsLead(),
                        report.getDeltaWorkoutsLead(),
                        report.getAverageFeedback(),
                        report.getMinimumFeedback(),
                        report.getDeltaMinimumFeedback()
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Error generating coach report CSV", e);
        }
    }
}