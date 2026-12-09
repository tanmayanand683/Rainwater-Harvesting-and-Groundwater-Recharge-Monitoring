package rwh.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

import rwh.service.ReportService;
import rwh.model.MonthlySummary;
import rwh.exception.InvalidInputException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Retrieve monthly summary as JSON
    @GetMapping
    public List<MonthlySummary> getMonthlyReport(
            @RequestParam("year") int year,
            @RequestParam("month") int month) {

        validateDate(year, month);

        return reportService.monthlySummaries(year, month);
    }

    // Retrieve formatted text report
    @GetMapping(
            value = "/text",
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public String getTextReport(
            @RequestParam("year") int year,
            @RequestParam("month") int month) {

        validateDate(year, month);

        return reportService.generateReport(year, month);
    }

    // Retrieve yearly harvesting and usage statistics
    @GetMapping("/yearly")
    public Map<String, double[]> getYearlyReport(
            @RequestParam("year") int year) {

        validateDate(year, 1);

        return Map.of(
                "harvested", reportService.yearlyHarvest(year),
                "used", reportService.yearlyUsage(year)
        );
    }

    private void validateDate(int year, int month) {

        if (year < 1000 || year > 9999 ||
                month < 1 || month > 12) {

            throw new InvalidInputException("Invalid year or month");
        }
    }
}