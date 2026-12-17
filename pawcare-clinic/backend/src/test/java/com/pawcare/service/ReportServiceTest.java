package com.pawcare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pawcare.entity.Stay;
import com.pawcare.enums.StayStatus;
import com.pawcare.repository.StayRepository;
import com.pawcare.util.BusinessDateProvider;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReportServiceTest {
  @Test
  void emptyDateReturnsZeroRevenueAndFourAvailablePerCage(){
    StayRepository stays=mock(StayRepository.class);
    when(stays.findAll()).thenReturn(List.of());
    ReportService service=new ReportService(stays,new BusinessDateProvider("2026-12-20"));
    Map<String,Object> report=service.daily("2026-12-26");
    Map<?,?> occupancy=(Map<?,?>)report.get("occupancy");
    assertEquals(4,((Map<?,?>)occupancy.get("SMALL")).get("available"));
    Map<?,?> revenue=(Map<?,?>)report.get("revenue");
    assertEquals(0,revenue.get("completedCount"));
    assertEquals(0,revenue.get("netRevenue"));
  }

  @Test
  void completedStayRevenueUsesCheckInDateAndFinalAmount(){
    StayRepository stays=mock(StayRepository.class);
    Stay stay=new Stay();
    stay.setStatus(StayStatus.COMPLETED);
    stay.setCheckInDate(LocalDate.of(2026,12,28));
    stay.setKennelType("SMALL");
    stay.setTotalPrice(600000); stay.setTotalFee(90000); stay.setDiscount(60000); stay.setFinalAmount(630000);
    when(stays.findAll()).thenReturn(List.of(stay));
    ReportService service=new ReportService(stays,new BusinessDateProvider("2026-12-20"));
    Map<?,?> revenue=(Map<?,?>)service.daily("2026-12-28").get("revenue");
    assertEquals(1,revenue.get("completedCount"));
    assertEquals(600000,revenue.get("grossRevenue"));
    assertEquals(90000,revenue.get("totalRescheduleFee"));
    assertEquals(60000,revenue.get("totalDiscount"));
    assertEquals(630000,revenue.get("netRevenue"));
  }
}
