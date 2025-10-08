package com.epam.edp.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.time.LocalDate;
import java.util.List;

@Service
public class ThymeleafEmailTemplateService {

    private final SpringTemplateEngine templateEngine;

    @Autowired
    public ThymeleafEmailTemplateService(org.thymeleaf.spring6.SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    // This method will render the email body using Thymeleaf
    public String buildWeeklyReportEmail(List<String> fileNames, LocalDate startDate, LocalDate endDate) {
        // Create the Thymeleaf context and add variables to it
        Context context = new Context();
        context.setVariable("fileNames", fileNames);
        context.setVariable("startDate", startDate.toString());
        context.setVariable("endDate", endDate.toString());

        // Render the template and return the resulting HTML
        return templateEngine.process("weeklyReportEmail", context);
    }

    public String buildDetailedReportEmail(List<List<String>> waiterReport, List<List<String>> locationReport, String startDate, String endDate) {
        Context context = new Context();
        context.setVariable("startDate", startDate);
        context.setVariable("endDate", endDate);
        context.setVariable("waiterReport", waiterReport); // Pass parsed waiter report
        context.setVariable("locationReport", locationReport); // Pass parsed location report

        return templateEngine.process("detailedReportEmail", context);
    }
}

