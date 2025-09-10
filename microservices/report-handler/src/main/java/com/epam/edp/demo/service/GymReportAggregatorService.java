package com.epam.edp.demo.service;


import com.epam.edp.demo.dto.GymReport;
import com.epam.edp.demo.entity.Report;

import java.util.List;

public interface GymReportAggregatorService {
    List<GymReport> processAggregate(List<Report> currentReprot, List<Report> previousReprot);
    void storeLatestReports(List<GymReport> reports);
    List<GymReport> getLatestReports();
}
