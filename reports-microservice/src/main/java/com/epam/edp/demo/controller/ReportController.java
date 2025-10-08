package com.epam.edp.demo.controller;

import com.epam.edp.demo.aws_dynamodb_s3.ReportServiceAWS;
import com.epam.edp.demo.service.ThymeleafEmailTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/report")
public class ReportController {

    @Autowired
    private ReportServiceAWS reportService;


    @Autowired
    private ThymeleafEmailTemplateService thymeleafEmailTemplateService;

    @GetMapping("/send")
    public String sendReport() {
        reportService.generateAndSendReports();
        return "Report generated and email sent successfully.";
    }

    @GetMapping("/previewEmail")
    public String previewWeeklyEmail(
            @RequestParam(defaultValue = "waiter_report_2023-10-10.csv") List<String> fileNames,
            @RequestParam(defaultValue = "2023-10-01") String startDate,
            @RequestParam(defaultValue = "2023-10-07") String endDate) {

        // Generate the report data
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        String[] reportContents = reportService.generateFile(start, end);

        // Parse CSV contents into lists for Thymeleaf
        List<List<String>> waiterReportData = parseCsvToList(reportContents[0]);
        List<List<String>> locationReportData = parseCsvToList(reportContents[1]);

        return thymeleafEmailTemplateService.buildDetailedReportEmail(waiterReportData, locationReportData, startDate, endDate);
    }

    // New helper method to parse CSV data into a list of rows and columns
    private List<List<String>> parseCsvToList(String csvContent) {
        List<List<String>> tableData = new ArrayList<>();
        String[] lines = csvContent.split("\n");

        for (String line : lines) {
            String[] cells = line.split(",");
            tableData.add(Arrays.asList(cells)); // Convert cells array to a list
        }

        return tableData;
    }
}
