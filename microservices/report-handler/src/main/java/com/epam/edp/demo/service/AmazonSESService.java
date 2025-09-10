package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.CoachReport;
import com.epam.edp.demo.dto.GymReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.RawMessage;
import software.amazon.awssdk.services.ses.model.SendRawEmailRequest;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Properties;

@Service
public class AmazonSESService {

    @Value("${aws.ses.sender.email}")
    private String senderEmail;

    @Value("${aws.ses.recipient.email}")
    private String recipientEmail;

    private static final String SUBJECT = "Weekly Gym & Coach Performance Reports";
    private static final String BODY_TEXT = "Weekly Gym & Coach Performance Reports,\r\n"
            + "Please find attached the weekly reports for gym performance and coach statistics.";

    private final SesClient sesClient;
    private final TemplateEngine templateEngine;
    private final GymReportAggregatorService gymAggregator;
    private final CoachReportAggregatorService coachAggregator;

    public AmazonSESService(SesClient sesClient, TemplateEngine templateEngine, GymReportAggregatorService gymAggregator,
                            CoachReportAggregatorService coachAggregator) {
        this.sesClient = sesClient;
        this.templateEngine = templateEngine;
        this.coachAggregator = coachAggregator;
        this.gymAggregator = gymAggregator;
    }

    public void sendMessage(String gymReportFilePath, String coachReportFilePath) throws MessagingException, IOException {

        Session session = Session.getDefaultInstance(new Properties());
        MimeMessage message = new MimeMessage(session);

        message.setSubject(SUBJECT, "UTF-8");
        message.setFrom(new InternetAddress(senderEmail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));

        String emailBody = generateEmailBody();


        MimeMultipart msgBody = new MimeMultipart("alternative");

        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setContent(BODY_TEXT, "text/plain; charset=UTF-8");

        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(emailBody, "text/html; charset=UTF-8");

        msgBody.addBodyPart(textPart);
        msgBody.addBodyPart(htmlPart);

        MimeBodyPart wrap = new MimeBodyPart();
        wrap.setContent(msgBody);

        MimeMultipart msg = new MimeMultipart("mixed");
        message.setContent(msg);
        msg.addBodyPart(wrap);

        addAttachment(msg, gymReportFilePath);
        addAttachment(msg, coachReportFilePath);

        try {
            System.out.println("Sending email with two CSV reports...");

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            message.writeTo(outputStream);
            ByteBuffer byteBuffer = ByteBuffer.wrap(outputStream.toByteArray());
            RawMessage rawMessage = RawMessage.builder()
                    .data(SdkBytes.fromByteBuffer(byteBuffer))
                    .build();

            SendRawEmailRequest rawEmailRequest = SendRawEmailRequest.builder()
                    .rawMessage(rawMessage)
                    .build();
            sesClient.sendRawEmail(rawEmailRequest);
            System.out.println("Email sent successfully!");

        } catch (Exception ex) {
            System.err.println("Email sending failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private String generateEmailBody() {
        // Get the report data for email content
        List<GymReport> gymReports = gymAggregator.getLatestReports();
        List<CoachReport> coachReports = coachAggregator.getLatestReports();

        int totalWorkouts = gymReports.stream()
                .mapToInt(GymReport::getWorkoutsLead)
                .sum();

        double avgAttendanceRate = gymReports.stream()
                .mapToDouble(gymReport -> {
                    String attendanceRate = gymReport.getAttendanceRate();
                    if (attendanceRate != null && !attendanceRate.isEmpty()) {
                        return Double.parseDouble(attendanceRate.replace("%", ""));
                    }
                    return 0.0;
                })
                .average()
                .orElse(0.0);

        double avgAttendanceDelta = gymReports.stream()
                .mapToDouble(gymReport -> {
                    String attendanceDelta = gymReport.getAttendanceDelta();
                    if (attendanceDelta != null && !attendanceDelta.isEmpty()) {
                        return Double.parseDouble(attendanceDelta.replace("%", ""));
                    }
                    return 0.0;
                })
                .average()
                .orElse(0.0);

        double avgFeedbackScore = gymReports.stream()
                .mapToDouble(GymReport::getAverageFeedback)
                .average()
                .orElse(0.0);

        CoachReport topCoachReport = coachReports.stream()
                .max((c1, c2) -> Double.compare(c1.getAverageFeedback(), c2.getAverageFeedback()))
                .orElse(null);

        String topCoach = topCoachReport != null ? topCoachReport.getCoach() : "N/A";
        double topCoachRating = topCoachReport != null ? topCoachReport.getAverageFeedback() : 0.0;

        StringBuilder improvementAreas = new StringBuilder();

        DoubleSummaryStatistics minFeedbackStats = gymReports.stream()
                .mapToDouble(GymReport::getMinimumFeedback)
                .summaryStatistics();

        if (minFeedbackStats.getMin() < 3.0) {
            improvementAreas.append("Some workout types received low minimum feedback scores (below 3.0). ");
        }

        long negativeDeltas = gymReports.stream()
                .filter(r -> {
                    String attendanceDelta = r.getAttendanceDelta();
                    double attendanceDeltaParsed = 0.0;
                    if (attendanceDelta != null && !attendanceDelta.isEmpty()) {
                        attendanceDeltaParsed = Double.parseDouble(attendanceDelta.replace("%", ""));
                    }
                    return attendanceDeltaParsed < -5.0;
                })
                .count();

        if (negativeDeltas > 0) {
            improvementAreas.append(negativeDeltas).append(" workout types showed significant attendance decrease (>5%). ");
        }

        LocalDate reportEndDate = LocalDate.now();
        LocalDate reportStartDate = reportEndDate.minusWeeks(1);
        LocalDate nextReportDate = reportEndDate.plusWeeks(1);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy");
        String reportPeriod = reportStartDate.format(formatter) + " - " + reportEndDate.format(formatter);

        Context context = new Context();
        context.setVariable("reportPeriod", reportPeriod);
        context.setVariable("totalWorkouts", totalWorkouts);
        context.setVariable("avgAttendanceRate", String.format("%.1f", avgAttendanceRate));
        context.setVariable("attendanceDelta", String.format("%.1f", avgAttendanceDelta));
        context.setVariable("avgFeedbackScore", String.format("%.1f", avgFeedbackScore));
        context.setVariable("topCoach", topCoach);
        context.setVariable("topCoachRating", String.format("%.1f", topCoachRating));
        context.setVariable("improvementAreas", improvementAreas.toString());
        context.setVariable("nextReportDate", nextReportDate.format(formatter));
        return templateEngine.process("email-template", context);
    }

    private void addAttachment(MimeMultipart msg, String filePath) throws MessagingException {
        if (filePath == null || filePath.isEmpty()) {
            System.err.println("File path is empty, skipping attachment.");
            return;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            System.err.println("File not found: " + filePath);
            return;
        }

        MimeBodyPart attachment = new MimeBodyPart();
        DataSource source = new FileDataSource(filePath);
        attachment.setDataHandler(new DataHandler(source));
        attachment.setFileName(file.getName());

        msg.addBodyPart(attachment);
    }
}