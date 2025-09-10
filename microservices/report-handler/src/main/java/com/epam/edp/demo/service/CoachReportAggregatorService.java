package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.CoachReport;
import com.epam.edp.demo.entity.Report;

import java.util.List;

public interface CoachReportAggregatorService {
    List<CoachReport> processAggregate(List<Report> currentReprot, List<Report> previousReprot);
    void storeLatestReports(List<CoachReport> reports);
    List<CoachReport> getLatestReports();

}
