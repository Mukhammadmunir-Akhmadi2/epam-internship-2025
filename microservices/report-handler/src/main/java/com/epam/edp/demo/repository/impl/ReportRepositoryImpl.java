package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.entity.Report;
import com.epam.edp.demo.repository.ReportRepository;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.util.List;
import java.util.Optional;

@Repository
public class ReportRepositoryImpl implements ReportRepository {

    private final DynamoDbTable<Report> reportTable;

    public ReportRepositoryImpl(DynamoDbTable<Report> reportTable) {
        this.reportTable = reportTable;
    }


    @Override
    public void saveReport(Report newReport) {
        reportTable.putItem(newReport);
    }

    @Override
    public Optional<Report> getReportByWorkoutId(String workoutId) {
        return reportTable.scan().items().stream().filter(report -> report.getWorkoutId().equals(workoutId)).findFirst();
    }

    @Override
    public List<Report> getAllReports() {
        return reportTable.scan().items().stream().toList();
    }

    @Override
    public void updateReport(Report report) {
        reportTable.updateItem(report);
    }
}
