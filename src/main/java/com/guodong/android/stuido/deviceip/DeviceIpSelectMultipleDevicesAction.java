package com.guodong.android.stuido.deviceip;

import com.android.tools.idea.run.deployment.selector.DevicesSelectedService;
import com.android.tools.idea.run.deployment.selector.SelectMultipleDevicesDialog;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;

public final class DeviceIpSelectMultipleDevicesAction extends AnAction {
    private final AnAction delegate;

    public DeviceIpSelectMultipleDevicesAction(AnAction delegate) {
        this.delegate = delegate;
        getTemplatePresentation().copyFrom(delegate.getTemplatePresentation());
    }

    @Override
    public void update(AnActionEvent event) {
        delegate.update(event);
    }

    @Override
    public void actionPerformed(AnActionEvent event) {
        Project project = event.getProject();
        if (project == null) {
            delegate.actionPerformed(event);
            return;
        }

        SelectMultipleDevicesDialog dialog = new SelectMultipleDevicesDialog(
                project,
                selectedProject -> DevicesSelectedService.getInstance(selectedProject)
        );
        SelectMultipleDevicesTableAdapter.adapt(dialog.getTable$intellij_android_core());
        dialog.showAndGet();
    }

    @Override
    public ActionUpdateThread getActionUpdateThread() {
        return delegate.getActionUpdateThread();
    }
}
