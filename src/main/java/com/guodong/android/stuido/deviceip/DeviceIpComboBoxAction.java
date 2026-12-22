package com.guodong.android.stuido.deviceip;

import com.android.ddmlib.IDevice;
import com.android.tools.idea.run.deployment.selector.DeploymentTarget;
import com.android.tools.idea.run.deployment.selector.DeploymentTargetDevice;
import com.android.tools.idea.run.deployment.selector.DevicesSelectedService;
import com.android.tools.idea.run.deployment.selector.SelectDeviceAction;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.actionSystem.Presentation;
import com.intellij.openapi.actionSystem.ex.ComboBoxAction;
import com.intellij.openapi.project.Project;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import javax.swing.JComponent;

/**
 * Created by john.wick on 2026/12/21
 */
public final class DeviceIpComboBoxAction extends ComboBoxAction {
    private final ComboBoxAction delegate;

    public DeviceIpComboBoxAction(ComboBoxAction delegate) {
        this.delegate = delegate;
        getTemplatePresentation().copyFrom(delegate.getTemplatePresentation());
        setSmallVariant(delegate.isSmallVariant());
    }

    @Override
    public void update(AnActionEvent event) {
        delegate.update(event);
        updateSelectedDeviceLabel(event);
    }

    @Override
    public ActionUpdateThread getActionUpdateThread() {
        return delegate.getActionUpdateThread();
    }

    @Override
    protected boolean shouldShowDisabledActions() {
        return true;
    }

    @Override
    protected DefaultActionGroup createPopupActionGroup(JComponent button, DataContext context) {
        DefaultActionGroup group = createDelegatePopupGroup(button, context);
        replaceDeviceActions(group);
        return group;
    }

    private DefaultActionGroup createDelegatePopupGroup(JComponent button, DataContext context) {
        try {
            Method method = delegate.getClass().getDeclaredMethod(
                    "createPopupActionGroup",
                    JComponent.class,
                    DataContext.class
            );
            method.setAccessible(true);
            return (DefaultActionGroup) method.invoke(delegate, button, context);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Unable to create the Android device selector", exception);
        }
    }

    private void replaceDeviceActions(DefaultActionGroup group) {
        for (AnAction child : group.getChildActionsOrStubs()) {
            if (child instanceof SelectDeviceAction selectDeviceAction) {
                group.replaceAction(child, new DeviceIpAction(selectDeviceAction));
            } else if (child instanceof DefaultActionGroup childGroup) {
                replaceDeviceActions(childGroup);
            }
        }
    }

    private void updateSelectedDeviceLabel(AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            return;
        }

        List<DeploymentTarget> selectedTargets =
                DevicesSelectedService.getInstance(project).getSelectedTargets();
        if (selectedTargets.size() != 1) {
            return;
        }

        DeploymentTargetDevice device = selectedTargets.get(0).getDevice();
        Presentation presentation = event.getPresentation();
        presentation.setText(formatLabel(device, presentation.getText()), false);
    }

    static String formatLabel(DeploymentTargetDevice device, String originalText) {
        String deviceAddress = getDeviceAddress(device);
        if (deviceAddress == null) {
            return originalText;
        }

        String disambiguator = device.getDisambiguator();
        if (originalText != null && !originalText.isBlank()) {
            if (disambiguator != null && !disambiguator.isBlank()
                    && originalText.contains(disambiguator)) {
                return originalText.replace(disambiguator, deviceAddress);
            }
            return originalText + " [" + deviceAddress + "]";
        }

        String name = device.getName();
        if (name == null || name.isBlank()) {
            return originalText;
        }
        return name + " [" + deviceAddress + "]";
    }

    private static String getDeviceAddress(DeploymentTargetDevice device) {
        IDevice ddmlibDevice = device.getDdmlibDevice();
        if (ddmlibDevice == null) {
            return null;
        }

        String serialNumber = ddmlibDevice.getSerialNumber();
        if (serialNumber == null || !serialNumber.matches("\\d{1,3}(\\.\\d{1,3}){3}(:\\d+)?")) {
            return null;
        }
        return serialNumber;
    }

    private final class DeviceIpAction extends AnAction {
        private final SelectDeviceAction delegateAction;
        private final DeploymentTargetDevice device;

        private DeviceIpAction(SelectDeviceAction delegateAction) {
            this.delegateAction = delegateAction;
            this.device = delegateAction.getDevice$intellij_android_core();
        }

        @Override
        public void update(AnActionEvent event) {
            delegateAction.update(event);
            Presentation presentation = event.getPresentation();
            presentation.setText(formatLabel(device, presentation.getText()), false);
        }

        @Override
        public void actionPerformed(AnActionEvent event) {
            delegateAction.actionPerformed(event);
        }

        @Override
        public ActionUpdateThread getActionUpdateThread() {
            return delegateAction.getActionUpdateThread();
        }
    }
}
