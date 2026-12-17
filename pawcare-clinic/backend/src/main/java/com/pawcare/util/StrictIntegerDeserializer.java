package com.pawcare.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;

public class StrictIntegerDeserializer extends JsonDeserializer<Integer> {
  @Override
  public Integer deserialize(JsonParser parser, DeserializationContext context) throws IOException {
    String value=parser.getValueAsString();
    if(value==null || !value.matches("-?[0-9]+")){
      throw com.fasterxml.jackson.databind.exc.InvalidFormatException.from(
        parser,"nights must be an integer",value,Integer.class);
    }
    try{
      return Integer.valueOf(value);
    }catch(NumberFormatException ex){
      throw com.fasterxml.jackson.databind.exc.InvalidFormatException.from(
        parser,"nights must be an integer",value,Integer.class);
    }
  }
}
