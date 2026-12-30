package com.guodong.android.stuido.deviceip;

import com.android.ddmlib.IDevice;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class DeviceAddressFormatter {
    private static final Pattern DEVICE_ADDRESS_PATTERN =
            Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}(:\\d+)?");
    private static final Pattern DEVICE_ADDRESS_IN_TEXT_PATTERN =
            Pattern.compile("(?<![\\d.])(\\d{1,3}(?:\\.\\d{1,3}){3}(?::\\d+)?)(?!\\d)");

    private DeviceAddressFormatter() {
    }

    static String getDeviceAddress(IDevice device) {
        return device == null ? null : getDeviceAddress(device.getSerialNumber());
    }

    static String getDeviceAddress(String serialNumber) {
        if (serialNumber == null || !DEVICE_ADDRESS_PATTERN.matcher(serialNumber).matches()) {
            return null;
        }
        return serialNumber;
    }

    static String findDeviceAddress(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        Matcher matcher = DEVICE_ADDRESS_IN_TEXT_PATTERN.matcher(text);
        return matcher.find() ? matcher.group(1) : null;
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
