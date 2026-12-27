package io.github.n3p_tun3.sidekick;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Set;

public class ServiceListTest {
    private static final String USSD = "com.bank/com.bank.Ussd", TALKBACK = "com.google/com.google.TalkBack", KEYS = "org.keys/org.keys.Fill";

    @Test
    public void readsMissingAndEmptySettings() {
        assertTrue(ServiceList.parse(null).isEmpty());
        assertTrue(ServiceList.parse("").isEmpty());
        assertTrue(ServiceList.parse(":junk:").isEmpty());
    }

    @Test
    public void shortAndLongNamesAreTheSameService() {
        assertEquals(Set.of(USSD), ServiceList.parse("com.bank/.Ussd:com.bank/com.bank.Ussd"));
    }

    @Test
    public void pausingLeavesOtherServicesRunning() {
        Set<String> enabled = ServiceList.parse(TALKBACK + ":" + USSD);
        Set<String> paused = ServiceList.common(enabled, Set.of(USSD, KEYS));
        assertEquals(Set.of(USSD), paused);
        assertEquals(TALKBACK, ServiceList.join(ServiceList.minus(enabled, paused)));
    }

    @Test
    public void restoringKeepsServicesTurnedOnMeanwhile() {
        assertEquals(KEYS + ":" + USSD, ServiceList.join(ServiceList.plus(ServiceList.parse(KEYS), ServiceList.parse(USSD))));
    }
}
