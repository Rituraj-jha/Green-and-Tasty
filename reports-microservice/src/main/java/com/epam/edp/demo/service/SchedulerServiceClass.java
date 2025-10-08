package com.epam.edp.demo.service;

import com.epam.edp.demo.aws_dynamodb_s3.ReportServiceAWS;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SchedulerServiceClass {
    @Autowired
    private ReportServiceAWS reportService;

    // Run every 7 days (604800000 milliseconds) after application start
//    @Scheduled(fixedRate = 604800000)
//    public void sendWeeklyReport() {
//        reportService.generateAndSendReports();
//    }

    @Scheduled(cron = "0 0 9 ? * MON", zone = "Asia/Kolkata")
    public void sendWeeklyReport() {
        reportService.generateAndSendReports();
    }
}
