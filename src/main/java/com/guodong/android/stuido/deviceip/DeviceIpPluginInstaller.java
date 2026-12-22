package com.guodong.android.stuido.deviceip;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.ex.ComboBoxAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;

/**
 * Created by john.wick on 2026/12/21
 */
public final class DeviceIpPluginInstaller implements StartupActivity.DumbAware {
    private static final String DEVICE_SELECTOR_ACTION_ID = "DeviceAndSnapshotComboBox";

    @Override
    public void runActivity(Project project) {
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
}