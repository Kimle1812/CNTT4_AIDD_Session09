package com.pawcare.dto.request;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.junit.jupiter.api.Test;

class CreateStayRequestTest {
  private final ObjectMapper mapper=new ObjectMapper();

  @Test
  void decimalNightsAreRejected(){
    String json="{\"petName\":\"Decimal\",\"ownerName\":\"Owner\",\"cageType\":\"SMALL\",\"checkInDate\":\"2026-12-27\",\"nights\":1.5}";
    assertThrows(InvalidFormatException.class,
      ()->mapper.readValue(json,CreateStayRequest.class));
  }

  @Test
  void integerNightsAreAccepted(){
    String json="{\"petName\":\"Whole\",\"ownerName\":\"Owner\",\"cageType\":\"SMALL\",\"checkInDate\":\"2026-12-27\",\"nights\":2}";
    org.junit.jupiter.api.Assertions.assertDoesNotThrow(
      ()->mapper.readValue(json,CreateStayRequest.class));
  }
}
