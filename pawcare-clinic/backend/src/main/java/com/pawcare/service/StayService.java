package com.pawcare.service;

import com.pawcare.dto.request.*;
import com.pawcare.dto.response.*;
import com.pawcare.entity.*;
import com.pawcare.enums.*;
import com.pawcare.exception.ApiException;
import com.pawcare.repository.*;
import com.pawcare.util.BusinessDateProvider;
import java.math.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StayService {
  private static final int CAPACITY=4;
  private final StayRepository stays;
  private final StayRescheduleHistoryRepository history;
  private final BusinessDateProvider dates;

  public StayService(StayRepository stays, StayRescheduleHistoryRepository history, BusinessDateProvider dates){
    this.stays=stays; this.history=history; this.dates=dates;
  }

  public List<StayResponse> list(String petName, String status){
    StayStatus parsed=null;
    if(status!=null && !status.isBlank()){
      try{ parsed=StayStatus.valueOf(status.trim().toUpperCase()); }
      catch(IllegalArgumentException ex){ throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid stay status"); }
    }
    String pet=(petName==null||petName.isBlank())?"":petName.trim();
    return stays.search(pet,parsed).stream().map(StayResponse::from).toList();
  }

  @Transactional
  public StayResponse create(CreateStayRequest request){
    LocalDate date=dates.parseStrict(request.checkInDate(),"checkInDate");
    if(date.isBefore(dates.today())) throw new ApiException(HttpStatus.BAD_REQUEST,"checkInDate cannot be before TODAY");
    String cage=request.cageType().name();
    String lockName="pawcare:capacity:"+date+":"+cage;
    acquireLock(lockName);
    try{
      stays.findCapacityRowsForUpdate(date,cage);
      long used=stays.countByCheckInDateAndKennelTypeAndStatus(date,cage,StayStatus.BOOKED);
      if(used>=CAPACITY) throw new ApiException(HttpStatus.CONFLICT,"New date is at full capacity");
      Stay stay=new Stay();
      stay.setPetName(request.petName().trim());
      stay.setOwnerName(request.ownerName().trim());
      stay.setKennelType(cage);
      stay.setCheckInDate(date);
      stay.setNights(request.nights());
      stay.setTotalPrice(("SMALL".equals(cage)?200000:250000)*request.nights());
      stay.setStatus(StayStatus.BOOKED);
      stay.setRescheduleCount(0); stay.setTotalFee(0); stay.setDiscount(0); stay.setFinalAmount(null);
      return StayResponse.from(stays.save(stay));
    }finally{
      stays.releaseNamedLock(lockName);
    }
  }

  @Transactional
  public StayResponse cancel(Long id){
    Stay stay=stays.findByIdForUpdate(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Stay not found"));
    if(stay.getStatus()!=StayStatus.BOOKED) throw new ApiException(HttpStatus.CONFLICT,"Only BOOKED stays can be cancelled");
    stay.setStatus(StayStatus.CANCELLED);
    return StayResponse.from(stays.save(stay));
  }

  @Transactional
  public Map<String,Object> reschedule(Long id, RescheduleRequest request){
    LocalDate newDate=dates.parseStrict(request.newCheckInDate(),"newCheckInDate");
    if(newDate.isBefore(dates.today())) throw new ApiException(HttpStatus.BAD_REQUEST,"newCheckInDate cannot be before TODAY");
    Stay stay=stays.findByIdForUpdate(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Stay not found"));
    String lockName="pawcare:capacity:"+newDate+":"+stay.getKennelType();
    acquireLock(lockName);
    try{
      stay=stays.findByIdForUpdate(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Stay not found"));
      if(stay.getStatus()!=StayStatus.BOOKED) throw new ApiException(HttpStatus.CONFLICT,"Only BOOKED stays can be rescheduled");
      if(stay.getRescheduleCount()>=2) throw new ApiException(HttpStatus.CONFLICT,"Maximum reschedule limit reached");
      if(stay.getCheckInDate().isBefore(dates.today())) throw new ApiException(HttpStatus.CONFLICT,"Old check-in date has already passed");
      if(newDate.equals(stay.getCheckInDate())) throw new ApiException(HttpStatus.BAD_REQUEST,"newCheckInDate must differ from current date");
      if(stays.countByCheckInDateAndKennelTypeAndStatus(newDate,stay.getKennelType(),StayStatus.BOOKED)>=CAPACITY)
        throw new ApiException(HttpStatus.CONFLICT,"New date is at full capacity");

      long notice=ChronoUnit.DAYS.between(dates.today(),stay.getCheckInDate());
      if(notice<0) throw new ApiException(HttpStatus.CONFLICT,"Old check-in date has already passed");
      int fee;
      if(notice>=3) fee=0;
      else if(notice>=1) fee=roundMoney(BigDecimal.valueOf(stay.getTotalPrice()).multiply(new BigDecimal("0.15")));
      else fee=roundMoney(BigDecimal.valueOf(stay.getTotalPrice()).multiply(new BigDecimal("0.30")));

      LocalDate oldDate=stay.getCheckInDate();
      stay.setCheckInDate(newDate);
      stay.setRescheduleCount(stay.getRescheduleCount()+1);
      stay.setTotalFee(stay.getTotalFee()+fee);
      stays.save(stay);
      StayRescheduleHistory entry=new StayRescheduleHistory();
      entry.setStay(stay); entry.setOldCheckInDate(oldDate); entry.setNewCheckInDate(newDate);
      entry.setNoticeDays((int)notice); entry.setFee(fee); entry.setRescheduledAt(dates.today());
      entry.setCreatedSequence(System.nanoTime());
      history.save(entry);
      List<HistoryResponse> historyList=history.findByStayIdOrderByCreatedSequenceAscIdAsc(id).stream().map(HistoryResponse::from).toList();
      return Map.of("stay",StayResponse.from(stay),"fee",fee,"history",historyList);
    }finally{
      stays.releaseNamedLock(lockName);
    }
  }

  public List<HistoryResponse> getHistory(Long id){
    stays.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Stay not found"));
    return history.findByStayIdOrderByCreatedSequenceAscIdAsc(id).stream().map(HistoryResponse::from).toList();
  }

  @Transactional
  public StayResponse complete(Long id, CompleteRequest request){
    Stay stay=stays.findByIdForUpdate(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Stay not found"));
    if(stay.getStatus()==StayStatus.CANCELLED) throw new ApiException(HttpStatus.CONFLICT,"Cancelled stays cannot be completed");
    if(stay.getStatus()==StayStatus.COMPLETED) throw new ApiException(HttpStatus.CONFLICT,"Stay is already completed");
    String code=request==null||request.loyaltyCode()==null?null:request.loyaltyCode().trim();
    int discount=0;
    if(code!=null && !code.isEmpty()){
      if(!"PAW10".equals(code)) throw new ApiException(HttpStatus.BAD_REQUEST,"Only PAW10 is accepted");
      if(stay.getNights()<2) throw new ApiException(HttpStatus.BAD_REQUEST,"PAW10 requires at least 2 nights");
      discount=Math.min(roundMoney(BigDecimal.valueOf(stay.getTotalPrice()).multiply(new BigDecimal("0.10"))),100000);
    }
    stay.setStatus(StayStatus.COMPLETED);
    stay.setDiscount(discount);
    stay.setFinalAmount(stay.getTotalPrice()+stay.getTotalFee()-discount);
    return StayResponse.from(stays.save(stay));
  }

  private int roundMoney(BigDecimal value){ return value.setScale(0,RoundingMode.HALF_UP).intValueExact(); }
  private void acquireLock(String lockName){
    Integer acquired=stays.acquireNamedLock(lockName);
    if(acquired==null || acquired!=1) throw new ApiException(HttpStatus.CONFLICT,"Could not acquire capacity lock");
  }
}
