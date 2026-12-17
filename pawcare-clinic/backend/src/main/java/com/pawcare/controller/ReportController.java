package com.pawcare.controller;

import com.pawcare.exception.ApiException;
import com.pawcare.service.ReportService;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
  private final ReportService service;
  public ReportController(ReportService service){this.service=service;}
  @GetMapping("/daily")
  public Map<String,Object> daily(@RequestParam(required=false) String date){
    if(date==null||date.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST,"date is required");
    return service.daily(date);
  }
}
