
package it.unifi.ast.ui;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import javax.swing.JLabel;
import java.awt.Font;
import javax.swing.SwingConstants;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import javax.swing.JTextField;
import java.awt.Insets;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;
import it.unifi.ast.model.Expense;
import java.util.List;
public class ExpensesPanel extends JPanel implements ExpenseView {
	
	private JButton deleteExpenseButton;
	private Runnable deleteExpenseListener;
    private static final long serialVersionUID = 1L;
    private final List<Expense> expenses;
    private JTextField descriptionTextField;
    private JTextField amountTextField;
    private JTextField dateTextField;
    private JTable expensesTable;
    private JComboBox<String> categoryComboBox;
    private Runnable addExpenseListener;
    public ExpensesPanel(List<Expense> expenses) {

    	if (expenses == null) {
    	    throw new IllegalArgumentException(
    	        "Expenses cannot be null"
    	    );
    	}

        this.expenses = expenses;

        setLayout(new BorderLayout());

        // Title and form container
        JPanel topPanel = new JPanel(new BorderLayout());

        JLabel expensesTitleLabel = new JLabel("Manage Expenses");
        expensesTitleLabel.setHorizontalAlignment(
                SwingConstants.CENTER);
        expensesTitleLabel.setFont(
                new Font("Tahoma", Font.BOLD, 22));

        topPanel.add(expensesTitleLabel, BorderLayout.NORTH);

        // Expense form
        JPanel addExpenseFormPanel = new JPanel();

        GridBagLayout gbl_addExpenseFormPanel = new GridBagLayout();
        gbl_addExpenseFormPanel.columnWidths =
                new int[]{0, 0, 0};
        gbl_addExpenseFormPanel.rowHeights =
                new int[]{0, 0, 0, 0, 0, 0};
        gbl_addExpenseFormPanel.columnWeights =
                new double[]{0.0, 1.0, Double.MIN_VALUE};
        gbl_addExpenseFormPanel.rowWeights =
                new double[]{0.0, 0.0, 0.0, 0.0, 0.0,
                        Double.MIN_VALUE};

        addExpenseFormPanel.setLayout(gbl_addExpenseFormPanel);

        // Description
        JLabel descriptionLabel = new JLabel("Description:");

        GridBagConstraints gbc_descriptionLabel =
                new GridBagConstraints();
        gbc_descriptionLabel.anchor = GridBagConstraints.EAST;
        gbc_descriptionLabel.insets =
                new Insets(0, 0, 5, 5);
        gbc_descriptionLabel.gridx = 0;
        gbc_descriptionLabel.gridy = 0;

        addExpenseFormPanel.add(
                descriptionLabel, gbc_descriptionLabel);

        descriptionTextField = new JTextField();
        descriptionTextField.setName("descriptionTextField");
        GridBagConstraints gbc_descriptionTextField =
                new GridBagConstraints();
        gbc_descriptionTextField.insets =
                new Insets(0, 0, 5, 0);
        gbc_descriptionTextField.weightx = 1.0;
        gbc_descriptionTextField.fill =
                GridBagConstraints.HORIZONTAL;
        gbc_descriptionTextField.gridx = 1;
        gbc_descriptionTextField.gridy = 0;

        addExpenseFormPanel.add(
                descriptionTextField, gbc_descriptionTextField);
        descriptionTextField.setColumns(30);

        // Amount
        JLabel amountLabel = new JLabel("Amount (€):");

        GridBagConstraints gbc_amountLabel =
                new GridBagConstraints();
        gbc_amountLabel.anchor = GridBagConstraints.EAST;
        gbc_amountLabel.insets =
                new Insets(0, 0, 5, 5);
        gbc_amountLabel.gridx = 0;
        gbc_amountLabel.gridy = 1;

        addExpenseFormPanel.add(amountLabel, gbc_amountLabel);


        amountTextField = new JTextField();
        amountTextField.setName("amountTextField");
        GridBagConstraints gbc_amountTextField =
                new GridBagConstraints();
        gbc_amountTextField.insets =
                new Insets(0, 0, 5, 0);
        gbc_amountTextField.weightx = 1.0;
        gbc_amountTextField.fill =
                GridBagConstraints.HORIZONTAL;
        gbc_amountTextField.gridx = 1;
        gbc_amountTextField.gridy = 1;

        addExpenseFormPanel.add(
                amountTextField, gbc_amountTextField);
        amountTextField.setColumns(30);

        // Category
        JLabel categoryLabel = new JLabel("Category:");

        GridBagConstraints gbc_categoryLabel =
                new GridBagConstraints();
        gbc_categoryLabel.anchor = GridBagConstraints.EAST;
        gbc_categoryLabel.insets =
                new Insets(0, 0, 5, 5);
        gbc_categoryLabel.gridx = 0;
        gbc_categoryLabel.gridy = 2;

        addExpenseFormPanel.add(
                categoryLabel, gbc_categoryLabel);

        categoryComboBox = new JComboBox<>();
        categoryComboBox.setName("categoryComboBox");
	     // Add expense categories
	     categoryComboBox.addItem("Food");
	     categoryComboBox.addItem("Transport");
	     categoryComboBox.addItem("Shopping");
	     categoryComboBox.addItem("Bills");
	     categoryComboBox.addItem("Health");
	     categoryComboBox.addItem("Education");
	     categoryComboBox.addItem("Entertainment");
	     categoryComboBox.addItem("Other");

        GridBagConstraints gbc_categoryComboBox =
                new GridBagConstraints();
        gbc_categoryComboBox.insets =
                new Insets(0, 0, 5, 0);
        gbc_categoryComboBox.weightx = 1.0;
        gbc_categoryComboBox.fill =
                GridBagConstraints.HORIZONTAL;
        gbc_categoryComboBox.gridx = 1;
        gbc_categoryComboBox.gridy = 2;

        addExpenseFormPanel.add(
                categoryComboBox, gbc_categoryComboBox);

        // Date
        JLabel dateLabel = new JLabel("Date:");

        GridBagConstraints gbc_dateLabel =
                new GridBagConstraints();
        gbc_dateLabel.anchor = GridBagConstraints.EAST;
        gbc_dateLabel.insets =
                new Insets(0, 0, 5, 5);
        gbc_dateLabel.gridx = 0;
        gbc_dateLabel.gridy = 3;

        addExpenseFormPanel.add(dateLabel, gbc_dateLabel);
        dateTextField = new JTextField();
        dateTextField.setName("dateTextField");
        GridBagConstraints gbc_dateTextField =
                new GridBagConstraints();
        gbc_dateTextField.insets =
                new Insets(0, 0, 5, 0);
        gbc_dateTextField.weightx = 1.0;
        gbc_dateTextField.fill =
                GridBagConstraints.HORIZONTAL;
        gbc_dateTextField.gridx = 1;
        gbc_dateTextField.gridy = 3;

        addExpenseFormPanel.add(
                dateTextField, gbc_dateTextField);
        dateTextField.setColumns(30);

        // Add Expense button
        JButton addExpenseButton =
                new JButton("Add Expense");
        addExpenseButton.setName("addExpenseButton");
        
        deleteExpenseButton = new JButton("Delete Expense");
        deleteExpenseButton.setName("deleteExpenseButton");
        
        GridBagConstraints gbc_addExpenseButton =
                new GridBagConstraints();
        gbc_addExpenseButton.anchor =
                GridBagConstraints.EAST;
        gbc_addExpenseButton.insets =
                new Insets(0, 0, 0, 5);
        gbc_addExpenseButton.gridx = 1;
        gbc_addExpenseButton.gridy = 4;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        buttonPanel.add(addExpenseButton);
        buttonPanel.add(deleteExpenseButton);

        GridBagConstraints gbc_buttonPanel = new GridBagConstraints();
        gbc_buttonPanel.gridx = 1;
        gbc_buttonPanel.gridy = 4;
        gbc_buttonPanel.anchor = GridBagConstraints.CENTER;
        gbc_buttonPanel.insets = new Insets(5, 0, 5, 0);

        addExpenseFormPanel.add(buttonPanel, gbc_buttonPanel);

     // Add Expense button functionality
     // Delegate button action to the controller
        addExpenseButton.addActionListener(e -> {
            if (addExpenseListener != null) {
                addExpenseListener.run();
            }
        });
        
        deleteExpenseButton.addActionListener(e -> {
            if (deleteExpenseListener != null) {
                deleteExpenseListener.run();
            }
        });

        JPanel formContainer = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        formContainer.add(addExpenseFormPanel);

        topPanel.add(formContainer, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Expense records section
        JPanel expenseTablePanel = new JPanel();
        expenseTablePanel.setLayout(
                new BorderLayout(0, 0));

        JLabel expenseTableTitleLabel =
                new JLabel("Expense Records");
        expenseTableTitleLabel.setFont(
                new Font("Tahoma", Font.BOLD, 16));

        expenseTablePanel.add(
                expenseTableTitleLabel, BorderLayout.NORTH);

        JScrollPane expenseScrollPane =
                new JScrollPane();

        expenseTablePanel.add(
                expenseScrollPane, BorderLayout.CENTER);

        expensesTable = new JTable();
        expensesTable.setName("expensesTable");
        expensesTable.setModel(new DefaultTableModel(
                new Object[][] {},
                new String[] {
                        "Date",
                        "Description",
                        "Category",
                        "Amount (€)"
                }
        ));

        expenseScrollPane.setViewportView(expensesTable);

        add(expenseTablePanel, BorderLayout.CENTER);
    }

    @Override
    public String getDescription() {
        return descriptionTextField.getText().trim();
    }

    @Override
    public String getAmount() {
        return amountTextField.getText().trim();
    }

    @Override
    public String getCategory() {
        return (String) categoryComboBox.getSelectedItem();
    }

    @Override
    public String getDate() {
        return dateTextField.getText().trim();
    }

    @Override
    public void setAddExpenseListener(Runnable listener) {
        this.addExpenseListener = listener;
    }
    
    @Override
    public void setDeleteExpenseListener(Runnable listener) {
        this.deleteExpenseListener = listener;
    }
    
    @Override
    public Long getSelectedExpenseId() {
        int selectedRow = expensesTable.getSelectedRow();

        if (selectedRow == -1) {
            return null;
        }

        int modelRow = expensesTable.convertRowIndexToModel(selectedRow);

        return expenses.get(modelRow).getId();
    }
    
    @Override
    public boolean confirmExpenseDeletion() {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this expense?",
            "Confirm Expense Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }
    
    
    @Override
    public void expenseDeleted(Long expenseId) {

        expenses.removeIf(expense ->
            expenseId.equals(expense.getId())
        );

        DefaultTableModel model =
            (DefaultTableModel) expensesTable.getModel();

        model.setRowCount(0);

        for (Expense expense : expenses) {
            model.addRow(new Object[] {
                expense.getDate(),
                expense.getDescription(),
                expense.getCategory(),
                expense.getAmount()
            });
        }
    }
    
    @Override
    public void showAllExpenses(List<Expense> expenses) {
        this.expenses.clear();
        this.expenses.addAll(expenses);

        DefaultTableModel model =
                (DefaultTableModel) expensesTable.getModel();

        model.setRowCount(0);

        for (Expense expense : expenses) {
            model.addRow(new Object[] {
                expense.getDate(),
                expense.getDescription(),
                expense.getCategory(),
                expense.getAmount()
            });
        }
    }

    @Override
    public void expenseAdded(Expense expense) {
        expenses.add(expense);

        DefaultTableModel model =
                (DefaultTableModel) expensesTable.getModel();

        model.addRow(new Object[] {
            expense.getDate(),
            expense.getDescription(),
            expense.getCategory(),
            expense.getAmount()
        });
    }

    @Override
    public void clearForm() {
        descriptionTextField.setText("");
        amountTextField.setText("");
        dateTextField.setText("");
    }

    @Override
    public void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}