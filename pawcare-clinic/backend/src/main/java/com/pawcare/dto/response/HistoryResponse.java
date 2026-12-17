package com.pawcare.dto.response;

import com.pawcare.entity.StayRescheduleHistory;

public record HistoryResponse(String oldCheckInDate,String newCheckInDate,Integer noticeDays,Integer fee,String rescheduledAt) {
  public static HistoryResponse from(StayRescheduleHistory h){
    return new HistoryResponse(h.getOldCheckInDate().toString(),h.getNewCheckInDate().toString(),h.getNoticeDays(),h.getFee(),h.getRescheduledAt().toString());
  }
}
