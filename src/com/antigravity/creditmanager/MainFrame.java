package com.antigravity.creditmanager;

import com.formdev.flatlaf.FlatDarkLaf;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.swing.FontIcon;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MainFrame extends JFrame {
    private JTextField emailField;
    private JSpinner renewDateSpinner;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField filterField;
    private static final DateTimeFormatter DT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public MainFrame() {
        setTitle("Antigravity Credit Manager");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Setup FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception e) {
            e.printStackTrace();
        }

        add(createTopPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);
        
        refreshTable();
    }

    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        String deviceId = getDeviceId();
        String encodedId = "";
        try {
            encodedId = URLEncoder.encode(deviceId, StandardCharsets.UTF_8.toString());
        } catch (Exception e) {
            encodedId = deviceId;
        }
        
        String url = "https://devsecit.com?clkid=" + encodedId;
        
        JLabel footerLabel = new JLabel("<html>DEV SEC IT - Free to use | <a href='" + url + "'>https://devsecit.com</a></html>");
        footerLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        footerLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                try {
                    Desktop.getDesktop().browse(new java.net.URI(url));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        
        panel.add(footerLabel);
        return panel;
    }

    private String getDeviceId() {
        try {
            return System.getenv("COMPUTERNAME") + "_" + System.getProperty("user.name");
        } catch (Exception e) {
            return "unknown_device";
        }
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Email ID:"));
        emailField = new JTextField(20);
        panel.add(emailField);

        panel.add(new JLabel("Renew Date & Time:"));
        renewDateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(renewDateSpinner, "yyyy-MM-dd HH:mm:ss");
        renewDateSpinner.setEditor(dateEditor);
        // Set default to 7 days from now
        renewDateSpinner.setValue(java.sql.Timestamp.valueOf(LocalDateTime.now().plusDays(7)));
        panel.add(renewDateSpinner);
        
        JButton addButton = new JButton("Add Credit", FontIcon.of(Feather.PLUS, 16, Color.WHITE));
        addButton.addActionListener(e -> {
            String email = emailField.getText();
            if (!email.isEmpty()) {
                java.util.Date dateValue = (java.util.Date) renewDateSpinner.getValue();
                LocalDateTime rDT = dateValue.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
                DatabaseHelper.addCredit(new CreditRecord(email, LocalDateTime.now(), rDT));
                emailField.setText("");
                refreshTable();
            }
        });
        panel.add(addButton);

        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));

        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.add(new JLabel("Filter by Date (YYYY-MM-DD):"));
        filterField = new JTextField(10);
        JButton filterButton = new JButton("Filter", FontIcon.of(Feather.SEARCH, 16, Color.WHITE));
        filterButton.addActionListener(e -> refreshTable());
        
        filterPanel.add(filterField);
        filterPanel.add(filterButton);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Email ID", "Created At", "Next Renew", "Used", "Edit", "Delete"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 4; // Buttons are editable
            }
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return Integer.class;
                return String.class;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(35);
        
        // Sorting
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        // Disable sorting for button columns
        sorter.setSortable(4, false);
        sorter.setSortable(5, false);
        sorter.setSortable(6, false);
        
        // Custom Renderer for Highlighting
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String renewStr = (String) table.getValueAt(row, 3);
                if (renewStr != null && !renewStr.isEmpty()) {
                    try {
                        LocalDateTime renewDT = LocalDateTime.parse(renewStr, DT_FORMATTER);
                        if (LocalDateTime.now().isAfter(renewDT)) {
                            c.setBackground(new Color(46, 125, 50)); // Dark Green
                            c.setForeground(Color.WHITE);
                        } else {
                            c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                            c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                        }
                    } catch (Exception e) {}
                }
                return c;
            }
        });

        // Button Columns
        setupButtonColumn(table, 4, Feather.PLAY, "Used (+7 Days)", e -> {
            int modelRow = Integer.parseInt(e.getActionCommand());
            int id = (int) tableModel.getValueAt(modelRow, 0);
            updateRenewDate(id, modelRow);
        });
        
        setupButtonColumn(table, 5, Feather.EDIT_2, "Edit", e -> {
            int modelRow = Integer.parseInt(e.getActionCommand());
            int id = (int) tableModel.getValueAt(modelRow, 0);
            editRecord(id, modelRow);
        });

        setupButtonColumn(table, 6, Feather.TRASH_2, "Delete", e -> {
            int modelRow = Integer.parseInt(e.getActionCommand());
            int id = (int) tableModel.getValueAt(modelRow, 0);
            if (JOptionPane.showConfirmDialog(this, "Delete this record?") == JOptionPane.YES_OPTION) {
                DatabaseHelper.deleteCredit(id);
                refreshTable();
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void setupButtonColumn(JTable table, int column, Feather icon, String tooltip, ActionListener listener) {
        new ButtonColumn(table, column, icon, tooltip, listener);
    }

    class ButtonColumn extends AbstractCellEditor implements TableCellRenderer, TableCellEditor, ActionListener {
        private JTable table;
        private JButton renderButton;
        private JButton editButton;
        private Feather icon;
        private ActionListener listener;

        public ButtonColumn(JTable table, int column, Feather icon, String tooltip, ActionListener listener) {
            this.table = table;
            this.icon = icon;
            this.listener = listener;
            
            renderButton = new JButton(FontIcon.of(icon, 16, Color.WHITE));
            renderButton.setBorderPainted(false);
            renderButton.setContentAreaFilled(false);
            
            editButton = new JButton(FontIcon.of(icon, 16, Color.YELLOW));
            editButton.setBorderPainted(false);
            editButton.setContentAreaFilled(false);
            editButton.addActionListener(this);
            
            table.getColumnModel().getColumn(column).setCellRenderer(this);
            table.getColumnModel().getColumn(column).setCellEditor(this);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.convertRowIndexToModel(table.getEditingRow());
            fireEditingStopped();
            
            // Invoke the listener with the correct row information
            // Since our listener uses getSelectedRow (which is unreliable),
            // We'll update the listener logic in createCenterPanel instead.
            // But let's trigger it normally first.
            listener.actionPerformed(new ActionEvent(table, ActionEvent.ACTION_PERFORMED, String.valueOf(row)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            renderButton.setIcon(FontIcon.of(icon, 16, isSelected ? Color.YELLOW : Color.WHITE));
            return renderButton;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            return editButton;
        }

        @Override
        public Object getCellEditorValue() { return ""; }
    }

    private void updateRenewDate(int id, int row) {
        String renewStr = (String) tableModel.getValueAt(row, 3);
        try {
            LocalDateTime nextRenew;
            if (renewStr == null || renewStr.isEmpty()) {
                nextRenew = LocalDateTime.now().plusDays(7);
            } else {
                LocalDateTime currentRenew = LocalDateTime.parse(renewStr, DT_FORMATTER);
                nextRenew = currentRenew.plusDays(7);
            }
            String email = (String) tableModel.getValueAt(row, 1);
            DatabaseHelper.updateCredit(new CreditRecord(id, email, null, nextRenew));
            
            // Update model directly to preserve sorting/view state
            tableModel.setValueAt(nextRenew.format(DT_FORMATTER), row, 3);
            table.repaint();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void editRecord(int id, int row) {
        String email = (String) tableModel.getValueAt(row, 1);
        String renewStr = (String) tableModel.getValueAt(row, 3);
        
        JTextField emailIn = new JTextField(email);
        JSpinner renewIn = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(renewIn, "yyyy-MM-dd HH:mm:ss");
        renewIn.setEditor(editor);

        if (renewStr != null && !renewStr.isEmpty()) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(renewStr, DT_FORMATTER);
                renewIn.setValue(java.sql.Timestamp.valueOf(ldt));
            } catch (Exception ignore) {}
        }
        
        Object[] message = { "Email:", emailIn, "Renew Date & Time:", renewIn };
        if (JOptionPane.showConfirmDialog(this, message, "Edit Record", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                java.util.Date dateValue = (java.util.Date) renewIn.getValue();
                LocalDateTime rDT = dateValue.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
                DatabaseHelper.updateCredit(new CreditRecord(id, emailIn.getText(), null, rDT));
                
                // Update model directly
                tableModel.setValueAt(emailIn.getText(), row, 1);
                tableModel.setValueAt(rDT.format(DT_FORMATTER), row, 3);
                table.repaint();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid Date/Time!");
            }
        }
    }

    private void refreshTable() {
        if (table != null && table.isEditing()) table.getCellEditor().stopCellEditing();
        tableModel.setRowCount(0);
        String filter = filterField.getText().trim();
        List<CreditRecord> records = DatabaseHelper.getCreditsByDate(filter);
        for (CreditRecord r : records) {
            tableModel.addRow(new Object[]{
                r.getId(), 
                r.getEmail(), 
                r.getDateTime().format(DT_FORMATTER),
                r.getRenewDateTime() != null ? r.getRenewDateTime().format(DT_FORMATTER) : "",
                "", "", ""
            });
        }
    }
}
