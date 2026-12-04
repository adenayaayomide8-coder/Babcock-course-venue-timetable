import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;

public class Timetable extends JFrame {
    JTextField txtCode, txtTitle, txtVenue, txtTime, txtLecturer, txtSearch;
    JComboBox<String> cmbDay;
    DefaultTableModel model;
    JTable table;

    public Timetable() {
        setTitle("Babcock University - Course Venue Timetable System");
        setSize(900, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // TOP TITLE
        JLabel title = new JLabel("BABCOCK UNIVERSITY - TIMETABLE SCHEDULING SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(new Color(0, 51, 153));
        add(title, BorderLayout.NORTH);

        // INPUT PANEL
        JPanel input = new JPanel(new GridLayout(3, 4, 5, 5));
        txtCode = new JTextField(); txtTitle = new JTextField();
        txtVenue = new JTextField(); txtTime = new JTextField();
        txtLecturer = new JTextField(); txtSearch = new JTextField();
        cmbDay = new JComboBox<>(new String[]{"Monday","Tuesday","Wednesday","Thursday","Friday"});

        input.add(new JLabel("Course Code:")); input.add(txtCode);
        input.add(new JLabel("Course Title:")); input.add(txtTitle);
        input.add(new JLabel("Venue:")); input.add(txtVenue);
        input.add(new JLabel("Day:")); input.add(cmbDay);
        input.add(new JLabel("Time:")); input.add(txtTime);
        input.add(new JLabel("Lecturer:")); input.add(txtLecturer);

        add(input, BorderLayout.CENTER);

        // TABLE
        String[] cols = {"Code", "Title", "Venue", "Day", "Time", "Lecturer"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.SOUTH);

        // Add sample Babcock data
        addRow("COS 201", "Computer Programming", "SCI LT1", "Monday", "8:00 - 10:00", "Dr. Adebayo");
        addRow("MTH 201", "Calculus", "SCI LT2", "Tuesday", "10:00 - 12:00", "Dr. Okonkwo");
        addRow("ENG 201", "English", "ARTS HALL", "Wednesday", "12:00 - 2:00", "Mrs. Johnson");

        // BUTTONS - THIS MAKES IT INTERACTIVE
        JPanel btnPanel = new JPanel();
        JButton btnAdd = new JButton("Add Course");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnSearch = new JButton("Search");
        JButton btnClear = new JButton("Clear");
        JButton btnExcel = new JButton("Export to Excel (CSV)");
        JButton btnPDF = new JButton("Export to PDF");

        btnPanel.add(btnAdd); btnPanel.add(btnDelete);
        btnPanel.add(txtSearch); btnPanel.add(btnSearch);
        btnPanel.add(btnClear); btnPanel.add(btnExcel); btnPanel.add(btnPDF);

        // We need to place buttons properly - use a wrapper
        JPanel southWrapper = new JPanel(new BorderLayout());
        southWrapper.add(new JScrollPane(table), BorderLayout.CENTER);
        southWrapper.add(btnPanel, BorderLayout.SOUTH);
        // Remove previous table add and use wrapper
        // Fix layout: remove old center table
        add(southWrapper, BorderLayout.SOUTH);

        // ACTIONS
        btnAdd.addActionListener(e -> {
            if (txtCode.getText().isEmpty() || txtTitle.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill Code and Title!");
                return;
            }
            // Check venue conflict - interactive validation
            for (int i = 0; i < model.getRowCount(); i++) {
                String v = model.getValueAt(i, 2).toString();
                String d = model.getValueAt(i, 3).toString();
                String t = model.getValueAt(i, 4).toString();
                if (v.equalsIgnoreCase(txtVenue.getText()) && d.equals(cmbDay.getSelectedItem()) && t.equals(txtTime.getText())) {
                    JOptionPane.showMessageDialog(this, "CONFLICT! Venue " + v + " already booked on " + d + " at " + t);
                    return;
                }
            }
            addRow(txtCode.getText(), txtTitle.getText(), txtVenue.getText(), cmbDay.getSelectedItem().toString(), txtTime.getText(), txtLecturer.getText());
            JOptionPane.showMessageDialog(this, "Course Added Successfully!");
            clearFields();
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row to delete!"); return; }
            model.removeRow(row);
        });

        btnSearch.addActionListener(e -> {
            String key = txtSearch.getText().toLowerCase();
            for (int i = 0; i < model.getRowCount(); i++) {
                if (model.getValueAt(i, 0).toString().toLowerCase().contains(key)) {
                    table.setRowSelectionInterval(i, i);
                    JOptionPane.showMessageDialog(this, "Found: " + model.getValueAt(i, 1));
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "Not Found!");
        });

        btnClear.addActionListener(e -> clearFields());

        btnExcel.addActionListener(e -> {
            try {
                FileWriter fw = new FileWriter("timetable.csv");
                fw.write("Course Code,Title,Venue,Day,Time,Lecturer\n");
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < 6; j++) fw.write(model.getValueAt(i, j) + (j==5?"\n":","));
                }
                fw.close();
                JOptionPane.showMessageDialog(this, "Exported to timetable.csv - Open in Excel!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.toString()); }
        });

        btnPDF.addActionListener(e -> {
            try {
                FileWriter fw = new FileWriter("timetable.txt");
                fw.write("BABCOCK UNIVERSITY TIMETABLE\n==========================\n");
                for (int i = 0; i < model.getRowCount(); i++) {
                    fw.write(model.getValueAt(i,0)+" | "+model.getValueAt(i,1)+" | "+model.getValueAt(i,2)+" | "+model.getValueAt(i,3)+" | "+model.getValueAt(i,4)+" | "+model.getValueAt(i,5)+"\n");
                }
                fw.close();
                JOptionPane.showMessageDialog(this, "Exported to timetable.txt - Print to PDF!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.toString()); }
        });

        // Click table to fill fields - interactive
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r != -1) {
                txtCode.setText(model.getValueAt(r, 0).toString());
                txtTitle.setText(model.getValueAt(r, 1).toString());
                txtVenue.setText(model.getValueAt(r, 2).toString());
                cmbDay.setSelectedItem(model.getValueAt(r, 3).toString());
                txtTime.setText(model.getValueAt(r, 4).toString());
                txtLecturer.setText(model.getValueAt(r, 5).toString());
            }
        });
    }

    void addRow(String a, String b, String c, String d, String e, String f) {
        model.addRow(new Object[]{a, b, c, d, e, f});
    }
    void clearFields() {
        txtCode.setText(""); txtTitle.setText(""); txtVenue.setText("");
        txtTime.setText(""); txtLecturer.setText(""); txtSearch.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Timetable().setVisible(true));
    }
}
