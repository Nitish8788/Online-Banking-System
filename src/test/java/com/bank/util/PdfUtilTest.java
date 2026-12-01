package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import com.bank.model.Txn;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class PdfUtilTest {
    @Test void statementProducesAPdfFile() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfUtil.statement(out, "Test User", "1234567890", new BigDecimal("500.00"),
                List.of(new Txn("DEPOSIT", new BigDecimal("500.00"), "Cash deposit", "2026-11-30 10:00:00")));
        byte[] bytes = out.toByteArray();
        assertTrue(bytes.length > 200);
        assertEquals("%PDF", new String(bytes, 0, 4, StandardCharsets.US_ASCII));
    }
}
