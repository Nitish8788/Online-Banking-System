package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ChartUtilTest {
    @Test void percentOfMax() {
        assertEquals(50, ChartUtil.percent(new BigDecimal("50"), new BigDecimal("100")));
        assertEquals(33, ChartUtil.percent(BigDecimal.ONE, new BigDecimal("3")));
        assertEquals(100, ChartUtil.percent(new BigDecimal("7"), new BigDecimal("7")));
    }
    @Test void percentIsZeroWhenThereIsNoMax() {
        assertEquals(0, ChartUtil.percent(new BigDecimal("5"), BigDecimal.ZERO));
        assertEquals(0, ChartUtil.percent(null, new BigDecimal("5")));
    }
    @Test void monthLabelIsShort() {
        assertEquals("Nov 26", ChartUtil.monthLabel("2026-11"));
        assertEquals("oops", ChartUtil.monthLabel("oops"));
    }
}
