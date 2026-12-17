package com.pawcare.dto.request;

import com.pawcare.enums.CageType;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.pawcare.util.StrictIntegerDeserializer;
import jakarta.validation.constraints.*;

public record CreateStayRequest(
  @NotBlank(message="petName must not be blank") @Size(max=100) String petName,
  @NotBlank(message="ownerName must not be blank") @Size(max=100) String ownerName,
  @NotNull(message="cageType is required") CageType cageType,
  @NotBlank(message="checkInDate is required") String checkInDate,
  @NotNull(message="nights is required") @Min(1) @Max(30)
  @JsonDeserialize(using=StrictIntegerDeserializer.class)
  Integer nights
) {}
