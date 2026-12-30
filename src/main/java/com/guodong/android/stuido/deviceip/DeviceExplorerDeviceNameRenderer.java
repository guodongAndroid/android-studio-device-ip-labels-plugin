package com.guodong.android.stuido.deviceip;

import com.android.adblib.ConnectedDevice;
import com.android.adblib.ConnectedDeviceKt;
import com.android.adblib.DeviceInfo;
import com.android.adblib.DeviceState;
import com.android.sdklib.AndroidVersion;
import com.android.sdklib.AndroidVersionUtils;
import com.android.sdklib.deviceprovisioner.DeviceHandle;
import com.android.sdklib.deviceprovisioner.DeviceProperties;
import com.android.tools.idea.deviceprovisioner.DeviceHandleRenderer;
import com.android.tools.idea.deviceprovisioner.DeviceHandleRendererKt;
import com.intellij.ui.ColoredListCellRenderer;
import com.intellij.ui.SimpleTextAttributes;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JList;
import javax.swing.ListModel;

final class DeviceExplorerDeviceNameRenderer extends ColoredListCellRenderer<DeviceHandle> {
    @Override
    protected void customizeCellRenderer(
            JList<? extends DeviceHandle> list,
            DeviceHandle device,
            int index,
            boolean selected,
            boolean hasFocus
    ) {
        if (device == null) {
            append("No Connected Devices", SimpleTextAttributes.ERROR_ATTRIBUTES);
            return;
        }

        List<DeviceHandle> allDevices = getDevices(list.getModel());
        String deviceAddress = getDeviceAddress(device);
        if (deviceAddress == null) {
            DeviceHandleRenderer.renderDevice(this, device, allDevices);
            return;
        }

        renderDeviceWithAddress(device, deviceAddress);
    }

    private void renderDeviceWithAddress(DeviceHandle device, String deviceAddress) {
        DeviceProperties properties = device.getState().getProperties();
        String title = DeviceAddressFormatter.collapseRepeatedAddressLabels(
                properties.getTitle(),
                deviceAddress
        );
        setIcon(properties.getIcon());
        append(title, SimpleTextAttributes.REGULAR_ATTRIBUTES);

        ConnectedDevice connectedDevice = device.getState().getConnectedDevice();
        DeviceInfo deviceInfo = connectedDevice == null
                ? null
                : ConnectedDeviceKt.getDeviceInfo(connectedDevice);
        if (deviceInfo == null) {
            append(
                    " (" + device.getState().getClass().getSimpleName() + ")",
                    SimpleTextAttributes.GRAYED_BOLD_ATTRIBUTES
            );
        } else if (deviceInfo.getDeviceState() != DeviceState.ONLINE) {
            append(
                    " (" + DeviceHandleRendererKt.titleCase(deviceInfo.getDeviceState().toString()) + ")",
                    SimpleTextAttributes.GRAYED_BOLD_ATTRIBUTES
            );
        }

        if (!DeviceAddressFormatter.containsAddressLabel(title, deviceAddress)) {
            append(
                    " " + DeviceAddressFormatter.formatAddressLabel(deviceAddress),
                    SimpleTextAttributes.GRAYED_BOLD_ATTRIBUTES
            );
        }

        AndroidVersion androidVersion = properties.getAndroidVersion();
        if (androidVersion != null) {
            append(
                    " (" + AndroidVersionUtils.getFullReleaseName(androidVersion, false, true) + ")",
                    SimpleTextAttributes.GRAY_ATTRIBUTES
            );
        }
    }

    static String getDeviceAddress(DeviceHandle device) {
        try {
            String identifierAddress = DeviceAddressFormatter.findDeviceAddress(
                    device.getId().getIdentifier()
            );
            if (identifierAddress != null) {
                return identifierAddress;
            }
        } catch (RuntimeException ignored) {
            // Fall through to the connected device serial number.
        }

        ConnectedDevice connectedDevice = device.getState().getConnectedDevice();
        if (connectedDevice == null) {
            return null;
        }

        try {
            return DeviceAddressFormatter.findDeviceAddress(
                    ConnectedDeviceKt.getSerialNumber(connectedDevice)
            );
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static List<DeviceHandle> getDevices(ListModel<?> model) {
        List<DeviceHandle> devices = new ArrayList<>(model.getSize());
        for (int index = 0; index < model.getSize(); index++) {
            Object element = model.getElementAt(index);
            if (element instanceof DeviceHandle device) {
                devices.add(device);
            }
        }
        return devices;
    }
}
