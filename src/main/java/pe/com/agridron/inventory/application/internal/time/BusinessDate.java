package pe.com.agridron.inventory.application.internal.time;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Business date of Inventory & Resource Management.
 *
 * <p>It uses the Peru time zone so that a date of today sent by the frontend is not
 * considered a future date when the server runs in UTC.</p>
 */
public final class BusinessDate {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Lima");

    private BusinessDate() {
    }

    public static LocalDate today() {
        return LocalDate.now(BUSINESS_ZONE);
    }
}
