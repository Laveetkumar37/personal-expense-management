
package it.unifi.ast.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.Component;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

class DashboardPanelTest {

    @Test
    void shouldMakeRecentExpensesTableNonEditable() {
        DashboardPanel panel = new DashboardPanel();

        JTable table = findTable(panel);

        assertThat(table).isNotNull();
        assertThat(table.isCellEditable(0, 0)).isFalse();
    }

    private JTable findTable(JPanel panel) {
        for (Component component : panel.getComponents()) {
            if (component instanceof JScrollPane scrollPane
                    && scrollPane.getViewport().getView() instanceof JTable table) {
                return table;
            }

            if (component instanceof JPanel childPanel) {
                JTable table = findTable(childPanel);
                if (table != null) {
                    return table;
                }
            }
        }

        return null;
    }

    @Test
    void shouldShowErrorDialog() throws Exception {
        DashboardPanel panel = new DashboardPanel();
        AtomicBoolean dialogShown = new AtomicBoolean(false);

        Thread dialogThread = new Thread(
                () -> panel.showError("Test error"));

        dialogThread.start();

        long deadline = System.currentTimeMillis() + 5000;

        while (System.currentTimeMillis() < deadline) {
            for (Window window : Window.getWindows()) {
                if (window instanceof Dialog dialog
                        && dialog.isShowing()
                        && dialog.getTitle().equals("Dashboard Error")) {
                    dialogShown.set(true);
                    SwingUtilities.invokeAndWait(() -> {
                        dialog.dispose();
                    });
                    break;
                }
            }

            if (dialogShown.get()) {
                break;
            }

            Thread.sleep(100);
        }

        assertThat(dialogShown.get()).isTrue();

        dialogThread.join(5000);
        assertThat(dialogThread.isAlive()).isFalse();
    }
}
