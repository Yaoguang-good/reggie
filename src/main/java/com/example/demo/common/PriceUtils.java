package com.example.demo.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 数据库中菜品/套餐价格以「分」为单位，购物车与订单金额以「元」为单位 */
public final class PriceUtils {

    private static final BigDecimal FEN_PER_YUAN = BigDecimal.valueOf(100);

    private PriceUtils() {
    }

    public static BigDecimal toYuan(BigDecimal fen) {
        return fen == null ? null : fen.divide(FEN_PER_YUAN, 2, RoundingMode.HALF_UP);
    }
}
