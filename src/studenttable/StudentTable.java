package studenttable;

import java.awt.BorderLayout;
import java.awt.EventQueue;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * A small Swing application that shows students in a table, lets the user add
 * and delete rows, run simple queries on the GPA column, and load/save a
 * comma-separated text file.
 */
public class StudentTable {

    /** Index of the GPA column in students.txt. */
    private static final int GPA_COLUMN = 3;

    private static final String DATA_FILE = "students.txt";
    private static final String SAVE_FILE = "students_copy.txt";

    private JFrame frame;
    private JTable table;
    private DefaultTableModel model;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                new StudentTable().frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public StudentTable() {
        initialize();
    }

    private void initialize() {
        frame = new JFrame("Student Table");
        frame.setBounds(100, 100, 600, 350);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        model = new DefaultTableModel();
        table = new JTable(model);
        frame.getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);

        loadDataFromFile(DATA_FILE);
        frame.setJMenuBar(createMenuBar());
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File
        JMenu fileMenu = new JMenu("File");
        JMenuItem load = new JMenuItem("Load " + DATA_FILE);
        load.addActionListener(e -> loadDataFromFile(DATA_FILE));
        JMenuItem save = new JMenuItem("Save as " + SAVE_FILE);
        save.addActionListener(e -> saveDataToFile(SAVE_FILE));
        fileMenu.add(load);
        fileMenu.add(save);

        // Maintenance
        JMenu maintenanceMenu = new JMenu("Maintenance");
        JMenuItem add = new JMenuItem("Add New Student");
        add.addActionListener(e -> addStudent());
        JMenuItem delete = new JMenuItem("Delete Selected Student");
        delete.addActionListener(e -> deleteSelectedStudent());
        maintenanceMenu.add(add);
        maintenanceMenu.add(delete);

        // Query
        JMenu queryMenu = new JMenu("Query");
        JMenuItem highest = new JMenuItem("Find Highest Grade Student");
        highest.addActionListener(e -> findHighestGrade());
        JMenuItem average = new JMenuItem("Calculate Average Grade");
        average.addActionListener(e -> calculateAverageGrade());
        JMenuItem count = new JMenuItem("Count # of Students >= given Grade");
        count.addActionListener(e -> countStudentsAtLeast());
        queryMenu.add(highest);
        queryMenu.add(average);
        queryMenu.add(count);

        // Help
        JMenu helpMenu = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(frame, "Student Table v1.0"));
        helpMenu.add(about);

        menuBar.add(fileMenu);
        menuBar.add(maintenanceMenu);
        menuBar.add(queryMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    // ---------------------------------------------------------------- Maintenance

    private void addStudent() {
        int columnCount = model.getColumnCount();
        String[] newRow = new String[columnCount];

        // Ask the user for each column's value
        for (int i = 0; i < columnCount; i++) {
            newRow[i] = JOptionPane.showInputDialog(frame, "Enter " + model.getColumnName(i) + ":");
            if (newRow[i] == null) {
                return; // cancelled
            }
        }
        model.addRow(newRow);
    }

    private void deleteSelectedStudent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            model.removeRow(table.convertRowIndexToModel(selectedRow));
        } else {
            JOptionPane.showMessageDialog(frame, "Please select a row to delete.");
        }
    }

    // ---------------------------------------------------------------- Queries

    /** Returns the GPA of a row, or null if it is missing or not a number. */
    private Double readGpa(int row) {
        if (model.getColumnCount() <= GPA_COLUMN) {
            return null;
        }
        Object value = model.getValueAt(row, GPA_COLUMN);
        if (value == null) {
            return null;
        }
        try {
            return Double.parseDouble(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void findHighestGrade() {
        double max = Double.NEGATIVE_INFINITY;
        int maxRow = -1;
        for (int row = 0; row < model.getRowCount(); row++) {
            Double gpa = readGpa(row);
            if (gpa != null && gpa > max) {
                max = gpa;
                maxRow = row;
            }
        }
        if (maxRow < 0) {
            JOptionPane.showMessageDialog(frame, "There are no valid GPA values.");
            return;
        }
        JOptionPane.showMessageDialog(frame,
                "The max GPA is = " + max + " (" + model.getValueAt(maxRow, 1) + ")");
        int viewRow = table.convertRowIndexToView(maxRow);
        table.setRowSelectionInterval(viewRow, viewRow);
    }

    private void calculateAverageGrade() {
        double sum = 0;
        int count = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            Double gpa = readGpa(row);
            if (gpa != null) {
                sum += gpa;
                count++;
            }
        }
        if (count == 0) {
            JOptionPane.showMessageDialog(frame, "There are no valid GPA values.");
            return;
        }
        JOptionPane.showMessageDialog(frame,
                String.format(Locale.US, "The average GPA is = %.2f", sum / count));
    }

    private void countStudentsAtLeast() {
        String input = JOptionPane.showInputDialog(frame, "Enter a grade:");
        if (input == null) {
            return; // cancelled
        }
        double limit;
        try {
            limit = Double.parseDouble(input.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "Please enter a valid number.");
            return;
        }

        int count = 0;
        for (int row = 0; row < model.getRowCount(); row++) {
            Double gpa = readGpa(row);
            if (gpa != null && gpa >= limit) {
                count++;
            }
        }
        JOptionPane.showMessageDialog(frame, count + " student(s) have a GPA >= " + limit);
    }

    // ---------------------------------------------------------------- File I/O

    private void loadDataFromFile(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            model.setDataVector(new Object[][] {}, new Object[] {});
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] values = line.split(",");
                for (int i = 0; i < values.length; i++) {
                    values[i] = values[i].trim();
                }
                if (isFirstLine) {
                    // first line = column headers
                    model.setColumnIdentifiers(values);
                    isFirstLine = false;
                } else {
                    model.addRow(values);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame,
                    "Could not read " + fileName + ": " + e.getMessage()
                            + "\nRun the program from the project folder.");
        }
    }

    private void saveDataToFile(String fileName) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            // column headers
            for (int i = 0; i < model.getColumnCount(); i++) {
                bw.write(model.getColumnName(i));
                if (i < model.getColumnCount() - 1) {
                    bw.write(",");
                }
            }
            bw.newLine();

            // rows
            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object value = model.getValueAt(row, col);
                    bw.write(value == null ? "" : value.toString());
                    if (col < model.getColumnCount() - 1) {
                        bw.write(",");
                    }
                }
                bw.newLine();
            }

            JOptionPane.showMessageDialog(frame, "Data saved successfully to " + fileName);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error saving file: " + e.getMessage());
        }
    }
}
