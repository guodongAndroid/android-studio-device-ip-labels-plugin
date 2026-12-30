package com.guodong.android.stuido.deviceip;

import com.android.tools.idea.run.deployment.selector.DeploymentTarget;
import com.android.tools.idea.run.deployment.selector.DeploymentTargetDevice;
import com.android.tools.idea.run.deployment.selector.SelectMultipleDevicesDialogTableModelRow;
import java.lang.reflect.Field;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;

final class SelectMultipleDevicesTableAdapter {
    private static final int DEVICE_MODEL_COLUMN_INDEX = 2;
    private static final String DEVICE_COLUMN_NAME = "Device";

    private SelectMultipleDevicesTableAdapter() {
    }

    static void adapt(JTable table) {
        int viewColumnIndex = table.convertColumnIndexToView(DEVICE_MODEL_COLUMN_INDEX);
        if (viewColumnIndex < 0) {
            return;
        }

        TableColumn column = table.getColumnModel().getColumn(viewColumnIndex);
        if (!DEVICE_COLUMN_NAME.equals(column.getHeaderValue())) {
            return;
        }

        TableCellRenderer delegate = column.getCellRenderer();
        if (delegate == null) {
            delegate = table.getDefaultRenderer(
                    table.getModel().getColumnClass(DEVICE_MODEL_COLUMN_INDEX)
            );
        }
        Field rowsField = getRowsField(table.getModel());
        if (delegate == null || rowsField == null) {
            return;
        }

        column.setCellRenderer(new DeviceAddressRenderer(delegate, rowsField));
    }

    private static Field getRowsField(TableModel model) {
        try {
            Field rowsField = model.getClass().getDeclaredField("rows");
            rowsField.setAccessible(true);
            return rowsField;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static final class DeviceAddressRenderer implements TableCellRenderer {
        private final TableCellRenderer delegate;
        private final Field rowsField;

        private DeviceAddressRenderer(TableCellRenderer delegate, Field rowsField) {
            this.delegate = delegate;
            this.rowsField = rowsField;
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {
            Object displayValue = value;
            String deviceAddress = getDeviceAddress(table, row, rowsField);
            if (deviceAddress != null) {
                displayValue = appendDeviceAddress(value, deviceAddress);
            }
            return delegate.getTableCellRendererComponent(
                    table,
                    displayValue,
                    isSelected,
                    hasFocus,
                    row,
                    column
            );
        }
    }

    private static String appendDeviceAddress(Object value, String deviceAddress) {
        String text = value == null ? "" : value.toString();
        if (DeviceAddressFormatter.containsAddressLabel(text, deviceAddress)) {
            return text;
        }

        String addressLabel = DeviceAddressFormatter.formatAddressLabel(deviceAddress);
        int htmlEndIndex = text.lastIndexOf("</html>");
        if (htmlEndIndex >= 0) {
            return text.substring(0, htmlEndIndex)
                    + " "
                    + addressLabel
                    + text.substring(htmlEndIndex);
        }
        return text.isBlank() ? addressLabel : text + " " + addressLabel;
    }

    private static String getDeviceAddress(
            JTable table,
            int viewRowIndex,
            Field rowsField
    ) {
        try {
            TableModel model = table.getModel();
            List<?> rows = (List<?>) rowsField.get(model);
            Object row = rows.get(table.convertRowIndexToModel(viewRowIndex));
            if (!(row instanceof SelectMultipleDevicesDialogTableModelRow modelRow)) {
                return null;
            }

            DeploymentTarget target = modelRow.getTarget();
            DeploymentTargetDevice device = target.getDevice();
            return DeviceAddressFormatter.getDeviceAddress(device.getDdmlibDevice());
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }
}
