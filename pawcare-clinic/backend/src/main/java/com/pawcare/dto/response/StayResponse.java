package com.pawcare.dto.response;

import com.pawcare.entity.Stay;

public record StayResponse(Long id,String petName,String ownerName,String kennelType,String checkInDate,Integer nights,Integer totalPrice,String status,Integer rescheduleCount,Integer totalFee,Integer discount,Integer finalAmount) {
  public static StayResponse from(Stay s){
    return new StayResponse(s.getId(),s.getPetName(),s.getOwnerName(),s.getKennelType(),s.getCheckInDate().toString(),s.getNights(),s.getTotalPrice(),s.getStatus().name(),s.getRescheduleCount(),s.getTotalFee(),s.getDiscount(),s.getFinalAmount());
  }
}
