package it.unifi.ast.ui;

import static org.assertj.core.api.Assertions.assertThat;

import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.JPanel;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.mockStatic;
import javax.swing.JOptionPane;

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
        for (java.awt.Component component : panel.getComponents()) {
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
    void shouldShowErrorDialog() {
        DashboardPanel panel = new DashboardPanel();

        try (MockedStatic<JOptionPane> mockedOptionPane =
                mockStatic(JOptionPane.class)) {

            panel.showError("Test error");

            mockedOptionPane.verify(() ->
                    JOptionPane.showMessageDialog(
                            panel,
                            "Test error",
                            "Dashboard Error",
                            JOptionPane.ERROR_MESSAGE
                    ));
        }
    }
}