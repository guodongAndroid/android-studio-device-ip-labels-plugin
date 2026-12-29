package com.guodong.android.stuido.deviceip;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DeviceAddressFormatter {
    private DeviceAddressFormatter() {
    }

    static String format(String text, String deviceAddress) {
        String normalizedText = collapseRepeatedAddressLabels(text, deviceAddress);
        String addressLabel = formatAddressLabel(deviceAddress);
        if (containsAddressLabel(normalizedText, deviceAddress)) {
            return normalizedText;
        }
        return normalizedText + " " + addressLabel;
    }

    static String collapseRepeatedAddressLabels(String text, String deviceAddress) {
        if (text == null || text.isBlank() || deviceAddress == null || deviceAddress.isBlank()) {
            return text;
        }

        String addressLabel = formatAddressLabel(deviceAddress);
        int firstAddressIndex = text.indexOf(addressLabel);
        if (firstAddressIndex < 0) {
            return text;
        }

        int firstAddressEnd = firstAddressIndex + addressLabel.length();
        String remainingText = text.substring(firstAddressEnd)
                .replaceAll(
                        "\\s*" + Pattern.quote(addressLabel),
                        Matcher.quoteReplacement("")
                );
        return text.substring(0, firstAddressEnd) + remainingText;
    }

    static boolean containsAddressLabel(String text, String deviceAddress) {
        return text != null && text.contains(formatAddressLabel(deviceAddress));
    }

    static String formatAddressLabel(String deviceAddress) {
        return "[" + deviceAddress + "]";
    }
}
