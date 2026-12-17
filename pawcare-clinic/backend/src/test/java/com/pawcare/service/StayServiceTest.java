package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.pawcare.dto.request.CompleteRequest;
import com.pawcare.entity.Stay;
import com.pawcare.enums.StayStatus;
import com.pawcare.exception.ApiException;
import com.pawcare.repository.*;
import com.pawcare.util.BusinessDateProvider;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StayServiceTest {
  private StayRepository stays;
  private StayRescheduleHistoryRepository history;
  private StayService service;

  @BeforeEach
  void setup(){
    stays=mock(StayRepository.class);
    history=mock(StayRescheduleHistoryRepository.class);
    service=new StayService(stays,history,new BusinessDateProvider("2026-12-20"));
  }

  @Test
  void paw10WithTwoNightsUsesTenPercentDiscount(){
    Stay stay=stay(600000,2);
    when(stays.findByIdForUpdate(1L)).thenReturn(Optional.of(stay));
    when(stays.save(any())).thenAnswer(invocation->invocation.getArgument(0));
    var response=service.complete(1L,new CompleteRequest("PAW10"));
    assertEquals(60000,response.discount());
    assertEquals(540000,response.finalAmount());
    assertEquals(StayStatus.COMPLETED,stay.getStatus());
  }

  @Test
  void paw10WithOneNightIsRejected(){
    Stay stay=stay(200000,1);
    when(stays.findByIdForUpdate(1L)).thenReturn(Optional.of(stay));
    assertThrows(ApiException.class,()->service.complete(1L,new CompleteRequest("PAW10")));
  }

  @Test
  void cancelledStayCannotBeCompleted(){
    Stay stay=stay(200000,2);
    stay.setStatus(StayStatus.CANCELLED);
    when(stays.findByIdForUpdate(1L)).thenReturn(Optional.of(stay));
    assertThrows(ApiException.class,()->service.complete(1L,new CompleteRequest(null)));
  }

  private Stay stay(int price,int nights){
    Stay stay=new Stay();
    stay.setId(1L); stay.setPetName("Test"); stay.setOwnerName("Owner");
    stay.setKennelType("SMALL"); stay.setNights(nights); stay.setTotalPrice(price);
    stay.setTotalFee(0); stay.setDiscount(0); stay.setStatus(StayStatus.BOOKED);
    stay.setRescheduleCount(0); stay.setCheckInDate(java.time.LocalDate.of(2026,12,25));
    return stay;
  }
}
