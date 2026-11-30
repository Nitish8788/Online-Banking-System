package com.bank.util;

import com.bank.model.Txn;
import java.util.List;

/** Builds the CSV text for the account statement download. */
public final class CsvUtil {
    private CsvUtil() { }

    /** Quotes a value if needed (comma, quote or newline), per CSV rules. */
    public static String escape(String value) {
        if (value == null) return "";
        boolean needQuotes = value.contains(",") || value.contains("\"") || value.contains("\n");
        String s = value.replace("\"", "\"\"");
        return needQuotes ? "\"" + s + "\"" : s;
    }

    public static String statement(List<Txn> list) {
        StringBuilder sb = new StringBuilder("Date,Type,Details,Amount\n");
        for (Txn t : list) {
            boolean credit = t.type().equals("DEPOSIT") || t.type().equals("TRANSFER_IN");
            sb.append(escape(t.createdAt())).append(',')
              .append(escape(t.type())).append(',')
              .append(escape(t.description())).append(',')
              .append(credit ? "+" : "-").append(t.amount()).append('\n');
        }
        return sb.toString();
    }
}
