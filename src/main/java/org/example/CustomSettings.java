package org.example;

import java.util.EnumMap;
import java.util.Map;

public class CustomSettings {

    public enum NotificationType {
        APPOINTMENT_REMINDER,
        TEST_RESULT_READY,
        NEW_ARTICLE,
        TEST_KIT_ORDERED,
        TEST_KIT_DELIVERED
    }

    private final Map<NotificationType, Boolean> enabled = new EnumMap<>(NotificationType.class);
    private final Map<NotificationType, String> titleTemplate = new EnumMap<>(NotificationType.class);
    private final Map<NotificationType, String> bodyTemplate = new EnumMap<>(NotificationType.class);

    public CustomSettings() {
        // Default - all enabled
        for (NotificationType t : NotificationType.values()) {
            enabled.put(t, true);
        }


        titleTemplate.put(NotificationType.APPOINTMENT_REMINDER, "Appointment Reminder");
        bodyTemplate.put(NotificationType.APPOINTMENT_REMINDER,
                "You have an appointment: {appointment} at {location} on {date} {time}");

        titleTemplate.put(NotificationType.TEST_RESULT_READY, "Test Result Ready");
        bodyTemplate.put(NotificationType.TEST_RESULT_READY,
                "Your test result for {testName} is available.");

        titleTemplate.put(NotificationType.NEW_ARTICLE, "New Article");
        bodyTemplate.put(NotificationType.NEW_ARTICLE,
                "Check out the new article on {topic}.");

        titleTemplate.put(NotificationType.TEST_KIT_ORDERED, "Test Kit Ordered");
        bodyTemplate.put(NotificationType.TEST_KIT_ORDERED,
                "Your test kit order ({orderId}) has been placed successfully.");

        titleTemplate.put(NotificationType.TEST_KIT_DELIVERED, "Test Kit Delivered");
        bodyTemplate.put(NotificationType.TEST_KIT_DELIVERED,
                "Your test kit order ({orderId}) has been delivered.");
    }

    public boolean isEnabled(NotificationType type) {
        return enabled.getOrDefault(type, true);
    }

    public void setEnabled(NotificationType type, boolean value) {
        enabled.put(type, value);
    }

    public String getTitleTemplate(NotificationType type) {
        return titleTemplate.getOrDefault(type, "");
    }

    public void setTitleTemplate(NotificationType type, String template) {
        titleTemplate.put(type, template == null ? "" : template.trim());
    }

    public String getBodyTemplate(NotificationType type) {
        return bodyTemplate.getOrDefault(type, "");
    }

    public void setBodyTemplate(NotificationType type, String template) {
        bodyTemplate.put(type, template == null ? "" : template.trim());
    }

    public Map<NotificationType, Boolean> enabledMap() { return enabled; }
    public Map<NotificationType, String> titleTemplateMap() { return titleTemplate; }
    public Map<NotificationType, String> bodyTemplateMap() { return bodyTemplate; }
}