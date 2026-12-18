package com.erp.util;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;

public final class SqlConstraintUtil {

    private SqlConstraintUtil() {
    }

    public static String resolveFriendlyMessage(DataIntegrityViolationException ex,
                                              String defaultMessage) {
        String causeMsg = collectMessages(ex).toLowerCase(Locale.ROOT);

        if (causeMsg.contains("duplicate entry")) {
            if (causeMsg.contains("sku")) {
                return "Product SKU already exists!";
            }
            if (causeMsg.contains("category_name")) {
                return "Category name already exists!";
            }
            return "A record with the same unique value already exists.";
        }

        if (causeMsg.contains("foreign key") || causeMsg.contains("products_ibfk_1")) {
            return "Referenced category does not exist or cannot be modified.";
        }

        if (causeMsg.contains("products_chk_")) {
            return "Numeric value violates database range constraints.";
        }

        return defaultMessage;
    }

    private static String collectMessages(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        Throwable current = throwable;
        int depth = 0;
        while (current != null && depth < 10) {
            if (current.getMessage() != null) {
                sb.append(current.getMessage()).append(' ');
            }
            current = current.getCause();
            depth++;
        }
        return sb.toString();
    }
}
