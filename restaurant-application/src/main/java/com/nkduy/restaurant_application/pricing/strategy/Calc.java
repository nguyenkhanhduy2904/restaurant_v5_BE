package com.nkduy.restaurant_application.pricing.strategy;

import java.math.BigDecimal;

public record Calc(
        BigDecimal discount,
        String reason
){
  public static Calc ok(BigDecimal discount){
      return new Calc(discount, null);
  }
  public static Calc rejected(String reason){
      return new Calc(null, reason);
  }
}
