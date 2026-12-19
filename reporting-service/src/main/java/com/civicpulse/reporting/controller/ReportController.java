package com.civicpulse.reporting.controller;
import com.civicpulse.reporting.dto.*;
import com.civicpulse.reporting.entity.*;
import com.civicpulse.reporting.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/reports")
public class ReportController {
    private final ReportService service;
    public ReportController(ReportService service){this.service=service;}
    @GetMapping("/summary") public KpiSummary summary(){return service.summary();}
    @GetMapping("/departments") public List<DepartmentPerformance> departments(){return service.departments();}
    @GetMapping("/trend") public List<DailyPoint> trend(@RequestParam(defaultValue="7") int days){return service.trend(days);}
    @GetMapping("/today") public List<DashboardMetric> today(){return service.today();}
    @PostMapping("/feedback") @ResponseStatus(HttpStatus.CREATED)
    public Feedback feedback(@Valid @RequestBody FeedbackRequest request){return service.addFeedback(request);}
    @GetMapping("/export") public ResponseEntity<String> export(){
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=department-report.csv")
          .contentType(MediaType.parseMediaType("text/csv")).body(service.exportCsv());
    }
}
