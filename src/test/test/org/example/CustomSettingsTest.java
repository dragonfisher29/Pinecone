package org.example;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CustomSettingsTest {



    @Test
    public void defaultNotificationsAreEnabled() {
        CustomSettings settings = new CustomSettings();

        for (CustomSettings.NotificationType type : CustomSettings.NotificationType.values()) {
            assertTrue(settings.isEnabled(type));
        }
    }

    @Test
    public void canDisableNotificationType() {
        CustomSettings settings = new CustomSettings();
        settings.setEnabled(CustomSettings.NotificationType.NEW_ARTICLE, false);

        assertFalse(settings.isEnabled(CustomSettings.NotificationType.NEW_ARTICLE));
    }

    @Test
    public void canUpdateTitleTemplate() {
        CustomSettings settings = new CustomSettings();
        settings.setTitleTemplate(CustomSettings.NotificationType.TEST_RESULT_READY, "Result Available");

        assertEquals("Result Available",
                settings.getTitleTemplate(CustomSettings.NotificationType.TEST_RESULT_READY));
    }

    @Test
    public void formatterReplacesTokens() {
        CustomSettings.Formatter formatter = new CustomSettings.Formatter();

        String template = "Appointment at {location} on {date}";
        Map<String, String> tokens = Map.of("location", "Clinic", "date", "June 1");

        assertEquals("Appointment at Clinic on June 1", formatter.format(template, tokens));
    }
}