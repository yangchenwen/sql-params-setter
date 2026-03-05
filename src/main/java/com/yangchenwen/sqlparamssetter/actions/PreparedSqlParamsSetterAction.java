package com.yangchenwen.sqlparamssetter.actions;

import com.intellij.notification.*;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.PlatformDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.SelectionModel;
import com.intellij.openapi.project.Project;
import com.yangchenwen.sqlparamssetter.i18n.SqlParamsSetterBundle;
import com.yangchenwen.sqlparamssetter.util.SqlUtil;
import org.apache.commons.lang3.StringUtils;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;

import static com.yangchenwen.sqlparamssetter.constants.Const.*;

/**
 * @author yangchenwen
 * @since 2020-06-09 15:27:40
 */
public class PreparedSqlParamsSetterAction extends AnAction {

    private static final NotificationGroup NOTIFICATION_GROUP;

    static {
        NOTIFICATION_GROUP = NotificationGroupManager.getInstance().getNotificationGroup(NOTIFY_GROUP);
    }

    @Override
    public void actionPerformed(AnActionEvent e) {

        final Editor editor = e.getData(PlatformDataKeys.EDITOR);
        if (editor == null) {
            return;
        }

        Project project = editor.getProject();
        if (project == null) {
            return;
        }

        // SelectionModel model = editor.getSelectionModel();
        // final String selectedMybatisLogs = model.getSelectedText();
        // if (StringUtils.isBlank(selectedMybatisLogs)) {
        //     return;
        // }

        String selectedMybatisLogs = "2026-03-05 00:02:00.005-[DEBUG]-[xxl-job, JobThread-15-1772640120004]-[org.apache.ibatis.logging.jdbc.BaseJdbcLogger:135] - ==>  Preparing: SELECT id," +
                "bom_product_id,bom_id,product_id,current_product_id,top_bom_id,num,valid_date,remind,last_modify_user_id,last_modify_user,last_modify_time,db,create_user_id,create_user," +
                "create_time,del_flag FROM bom_product_spare WHERE del_flag=0 AND (db = ? AND remind = ? AND valid_date < ?)\n" +
                "2026-03-05 00:02:00.006-[DEBUG]-[xxl-job, JobThread-15-1772640120004]-[org.apache.ibatis.logging.jdbc.BaseJdbcLogger:135] - ==> Parameters: 13(Long), 0(Integer), 2026-03-05" +
                "(LocalDate)";

        String sql;
        try {
            sql = SqlUtil.parse(selectedMybatisLogs);
        } catch (Exception ex) {
            notify(project, SqlParamsSetterBundle.message("action.error.failed", ex.toString()), NotificationType.ERROR);
            return;
        }

        if (StringUtils.isBlank(sql)) {
            notify(project, String.format(
                    SqlParamsSetterBundle.message("action.error.selection.required", SEPARATOR_PREPARING, SEPARATOR_PARAMETER),
                    SEPARATOR_PREPARING, SEPARATOR_PARAMETER), NotificationType.WARNING);
            return;
        }

        StringSelection selection = new StringSelection(sql);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);
        notify(project, SqlParamsSetterBundle.message("action.success.message"), NotificationType.INFORMATION);
    }

    private void notify(Project project, String message, NotificationType type) {
        Notification success = NOTIFICATION_GROUP.createNotification(message, type);
        Notifications.Bus.notify(success, project);
    }
}
