package com.pawcare.util;

import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BusinessDateProvider {
  private final LocalDate today;
  public BusinessDateProvider(@Value("${pawcare.today:2026-12-20}") String today) {
    this.today = LocalDate.parse(today);
  }
  public LocalDate today(){ return today; }
  public LocalDate parseStrict(String value, String fieldName){
    if(value == null || value.isBlank()) throw new IllegalArgumentException(fieldName + " is required");
    if(!value.matches("\\d{4}-\\d{2}-\\d{2}")) throw new IllegalArgumentException(fieldName + " must use YYYY-MM-DD");
    try { return LocalDate.parse(value); }
    catch(java.time.format.DateTimeParseException ex){ throw new IllegalArgumentException(fieldName + " is not a valid calendar date"); }
  }
}
