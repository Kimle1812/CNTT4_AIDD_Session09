package com.pawcare.service;

import com.pawcare.enums.StayStatus;
import com.pawcare.repository.StayRepository;
import com.pawcare.util.BusinessDateProvider;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class ReportService {
  private final StayRepository stays;
  private final BusinessDateProvider dates;
  public ReportService(StayRepository stays,BusinessDateProvider dates){this.stays=stays;this.dates=dates;}

  public Map<String,Object> daily(String rawDate){
    LocalDate date=dates.parseStrict(rawDate,"date");
    var all=stays.findAll();
    int smallUsed=(int)all.stream().filter(s->s.getStatus()==StayStatus.BOOKED && s.getCheckInDate().equals(date) && "SMALL".equals(s.getKennelType())).count();
    int largeUsed=(int)all.stream().filter(s->s.getStatus()==StayStatus.BOOKED && s.getCheckInDate().equals(date) && "LARGE".equals(s.getKennelType())).count();
    var completed=all.stream().filter(s->s.getStatus()==StayStatus.COMPLETED && s.getCheckInDate().equals(date)).toList();
    int gross=completed.stream().mapToInt(s->s.getTotalPrice()).sum();
    int fees=completed.stream().mapToInt(s->s.getTotalFee()).sum();
    int discount=completed.stream().mapToInt(s->s.getDiscount()).sum();
    int net=completed.stream().mapToInt(s->s.getFinalAmount()==null?s.getTotalPrice()+s.getTotalFee()-s.getDiscount():s.getFinalAmount()).sum();
    Map<String,Object> small=Map.of("capacity",4,"used",smallUsed,"available",Math.max(0,4-smallUsed));
    Map<String,Object> large=Map.of("capacity",4,"used",largeUsed,"available",Math.max(0,4-largeUsed));
    Map<String,Object> revenue=Map.of("completedCount",completed.size(),"grossRevenue",gross,"totalRescheduleFee",fees,"totalDiscount",discount,"netRevenue",net);
    return Map.of("date",date.toString(),"occupancy",Map.of("SMALL",small,"LARGE",large),"revenue",revenue);
  }
}
