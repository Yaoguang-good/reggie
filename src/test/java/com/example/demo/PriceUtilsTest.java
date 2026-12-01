package com.example.demo;

import com.example.demo.common.PriceUtils;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PriceUtilsTest {

    @Test
    void convertsFenToYuan() {
        assertEquals(new BigDecimal("2.00"), PriceUtils.toYuan(new BigDecimal("200")));
        assertEquals(new BigDecimal("2.50"), PriceUtils.toYuan(new BigDecimal("250")));
        assertEquals(new BigDecimal("62.00"), PriceUtils.toYuan(new BigDecimal("6200")));
        assertEquals(new BigDecimal("4.50"), PriceUtils.toYuan(new BigDecimal("450")));
    }

    @Test
    void keepsNullPriceNull() {
        assertNull(PriceUtils.toYuan(null));
    }
}
