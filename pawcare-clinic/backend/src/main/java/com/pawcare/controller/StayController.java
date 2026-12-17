package com.pawcare.controller;

import com.pawcare.dto.request.*;
import com.pawcare.dto.response.*;
import com.pawcare.service.StayService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stays")
public class StayController {
  private final StayService service;
  public StayController(StayService service){this.service=service;}

  @GetMapping
  public List<StayResponse> list(@RequestParam(required=false) String petName,@RequestParam(required=false) String status){
    return service.list(petName,status);
  }
  @PostMapping
  public ResponseEntity<StayResponse> create(@Valid @RequestBody CreateStayRequest request){
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
  }
  @PatchMapping("/{id}/cancel")
  public StayResponse cancel(@PathVariable Long id){ return service.cancel(id); }
  @PatchMapping("/{id}/reschedule")
  public Map<String,Object> reschedule(@PathVariable Long id,@RequestBody RescheduleRequest request){ return service.reschedule(id,request); }
  @GetMapping("/{id}/reschedule-history")
  public List<HistoryResponse> history(@PathVariable Long id){ return service.getHistory(id); }
  @PatchMapping("/{id}/complete")
  public StayResponse complete(@PathVariable Long id,@RequestBody(required=false) CompleteRequest request){ return service.complete(id,request); }
}
