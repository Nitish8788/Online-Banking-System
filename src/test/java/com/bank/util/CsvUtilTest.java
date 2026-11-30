package com.bank.util;

import static org.junit.jupiter.api.Assertions.*;
import com.bank.model.Txn;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvUtilTest {
    @Test void escapeLeavesPlainTextAlone() {
        assertEquals("Cash deposit", CsvUtil.escape("Cash deposit"));
        assertEquals("", CsvUtil.escape(null));
    }
    @Test void escapeQuotesCommasAndQuotes() {
        assertEquals("\"a,b\"", CsvUtil.escape("a,b"));
        assertEquals("\"say \"\"hi\"\"\"", CsvUtil.escape("say \"hi\""));
    }
    @Test void statementHasHeaderAndSignedAmounts() {
        List<Txn> list = List.of(
            new Txn("DEPOSIT", new BigDecimal("100.00"), "Cash deposit", "2026-11-30 10:00:00"),
            new Txn("WITHDRAW", new BigDecimal("40.00"), "Cash withdrawal", "2026-11-30 11:00:00"));
        String[] lines = CsvUtil.statement(list).split("\n");
        assertEquals("Date,Type,Details,Amount", lines[0]);
        assertEquals("2026-11-30 10:00:00,DEPOSIT,Cash deposit,+100.00", lines[1]);
        assertEquals("2026-11-30 11:00:00,WITHDRAW,Cash withdrawal,-40.00", lines[2]);
    }
    @Test void emptyStatementHasOnlyHeader() {
        assertEquals("Date,Type,Details,Amount\n", CsvUtil.statement(List.of()));
    }
}
