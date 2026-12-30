package com.guodong.android.stuido.deviceip;

import com.android.sdklib.deviceprovisioner.DeviceHandle;
import com.android.tools.idea.device.explorer.DeviceExplorerToolWindowFactory;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.ex.ComboBoxAction;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowManager;
import com.intellij.openapi.wm.ex.ToolWindowManagerListener;
import com.intellij.openapi.wm.ex.ToolWindowManagerListener.ToolWindowManagerEventType;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentManager;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import javax.swing.JComboBox;

/**
 * Created by john.wick on 2026/12/21
 */
public final class DeviceIpPluginInstaller implements StartupActivity.DumbAware {
    private static final String DEVICE_SELECTOR_ACTION_ID = "DeviceAndSnapshotComboBox";
    private static final String SELECT_MULTIPLE_DEVICES_ACTION_ID = "SelectMultipleDevices";
    private static final String DEVICE_EXPLORER_RENDERER_CLASS =
            "com.android.tools.idea.device.explorer.ui.DeviceExplorerViewImpl$DeviceNameRenderer";
    private static final String DEVICE_EXPLORER_RENDERER_INSTALLED =
            DeviceIpPluginInstaller.class.getName() + ".deviceExplorerRendererInstalled";

    @Override
    public void runActivity(Project project) {
        installDeviceSelector(project);
        installSelectMultipleDevicesAction();
        installDeviceExplorerRenderer(project);
    }

    private void installDeviceSelector(Project project) {
        ActionManager actionManager = ActionManager.getInstance();
        AnAction currentAction = actionManager.getAction(DEVICE_SELECTOR_ACTION_ID);
        if (currentAction instanceof ComboBoxAction
                && !(currentAction instanceof DeviceIpComboBoxAction)) {
            actionManager.replaceAction(
                    DEVICE_SELECTOR_ACTION_ID,
                    new DeviceIpComboBoxAction((ComboBoxAction) currentAction)
            );
        }
    }

    private void installSelectMultipleDevicesAction() {
        ActionManager actionManager = ActionManager.getInstance();
        AnAction currentAction = actionManager.getAction(SELECT_MULTIPLE_DEVICES_ACTION_ID);
        if (currentAction != null
                && !(currentAction instanceof DeviceIpSelectMultipleDevicesAction)) {
            actionManager.replaceAction(
                    SELECT_MULTIPLE_DEVICES_ACTION_ID,
                    new DeviceIpSelectMultipleDevicesAction(currentAction)
            );
        }
    }

    private void installDeviceExplorerRenderer(Project project) {
        project.getMessageBus()
                .connect(project)
                .subscribe(ToolWindowManagerListener.TOPIC, new ToolWindowManagerListener() {
                    @Override
                    public void toolWindowsRegistered(
                            List<String> toolWindowIds,
                            ToolWindowManager toolWindowManager
                    ) {
                        toolWindowIds.forEach(toolWindowId -> scheduleRendererInstall(project, toolWindowId));
                    }

                    @Override
                    public void stateChanged(
                            ToolWindowManager toolWindowManager,
                            ToolWindow toolWindow,
                            ToolWindowManagerEventType changeType
                    ) {
                        if (changeType == ToolWindowManagerEventType.ShowToolWindow
                                || changeType == ToolWindowManagerEventType.ToolWindowAvailable) {
                            scheduleRendererInstall(project, toolWindow.getId());
                        }
                    }
                });
        scheduleRendererInstall(project, DeviceExplorerToolWindowFactory.TOOL_WINDOW_ID);
    }

    private static void scheduleRendererInstall(Project project, String toolWindowId) {
        if (!DeviceExplorerToolWindowFactory.TOOL_WINDOW_ID.equals(toolWindowId)) {
            return;
        }

        ApplicationManager.getApplication().invokeLater(() -> {
            if (!project.isDisposed()) {
                replaceDeviceExplorerRenderer(project);
            }
        });
    }

    private static void replaceDeviceExplorerRenderer(Project project) {
        ToolWindow toolWindow = ToolWindowManager.getInstance(project)
                .getToolWindow(DeviceExplorerToolWindowFactory.TOOL_WINDOW_ID);
        if (toolWindow == null) {
            return;
        }

        ContentManager contentManager = toolWindow.getContentManagerIfCreated();
        if (contentManager == null) {
            return;
        }

        for (Content content : contentManager.getContents()) {
            replaceDeviceExplorerRenderer(content.getComponent());
        }
    }

    private static void replaceDeviceExplorerRenderer(Component component) {
        if (component instanceof JComboBox<?> comboBox && isDeviceExplorerComboBox(comboBox)) {
            installRenderer(comboBox);
        }

        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                replaceDeviceExplorerRenderer(child);
            }
        }
    }

    private static boolean isDeviceExplorerComboBox(JComboBox<?> comboBox) {
        Object renderer = comboBox.getRenderer();
        if (renderer != null
                && DEVICE_EXPLORER_RENDERER_CLASS.equals(renderer.getClass().getName())) {
            return true;
        }
        if (renderer instanceof DeviceExplorerDeviceNameRenderer) {
            return true;
        }

        for (int index = 0; index < comboBox.getItemCount(); index++) {
            if (comboBox.getItemAt(index) instanceof DeviceHandle) {
                return true;
            }
        }
        return false;
    }

    private static void installRenderer(JComboBox<?> comboBox) {
        if (Boolean.TRUE.equals(comboBox.getClientProperty(DEVICE_EXPLORER_RENDERER_INSTALLED))) {
            if (!(comboBox.getRenderer() instanceof DeviceExplorerDeviceNameRenderer)) {
                replaceRenderer(comboBox);
            }
            return;
        }

        comboBox.putClientProperty(DEVICE_EXPLORER_RENDERER_INSTALLED, Boolean.TRUE);
        comboBox.addPropertyChangeListener("renderer", event -> {
            if (!(event.getNewValue() instanceof DeviceExplorerDeviceNameRenderer)) {
                replaceRenderer(comboBox);
            }
        });
        replaceRenderer(comboBox);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void replaceRenderer(JComboBox<?> comboBox) {
        ((JComboBox) comboBox).setRenderer(new DeviceExplorerDeviceNameRenderer());
    }
}
