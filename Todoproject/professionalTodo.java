import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Scanner;

public class ProfessionalTodo extends JFrame {
    private DefaultListModel<String> taskModel;
    private JList<String> taskList;
    private JTextField taskInput;
    private JLabel statusLabel; // New: Status bar
    private final String FILE_NAME = "tasks_data.txt";

    public ProfessionalTodo() {
        setTitle("Enhanced Task Manager");
        setSize(450, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // 1. Header
        JLabel header = new JLabel("My Checklist");
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setBorder(new EmptyBorder(30, 25, 5, 25));
        add(header, BorderLayout.NORTH);

        // 2. Task List
        taskModel = new DefaultListModel<>();
        loadTasks();

        taskList = new JList<>(taskModel);
        taskList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        taskList.setFixedCellHeight(45);
        taskList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        taskList.setSelectionBackground(new Color(232, 240, 254));

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBorder(new EmptyBorder(10, 25, 10, 25));
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // 3. Control & Status Panel
        JPanel mainFooter = new JPanel(new BorderLayout());
        mainFooter.setBackground(Color.WHITE);

        // Input and Buttons
        JPanel controlPanel = new JPanel(new BorderLayout(10, 10));
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(new EmptyBorder(10, 25, 10, 25));

        taskInput = new JTextField();
        taskInput.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        taskInput.setPreferredSize(new Dimension(0, 45));
        taskInput.setToolTipText("Type here and press Enter");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        JButton addBtn = new JButton("Add");
        styleButton(addBtn, new Color(52, 168, 83));

        JButton deleteBtn = new JButton("Delete");
        styleButton(deleteBtn, new Color(234, 67, 53));

        JButton clearBtn = new JButton("Clear All");
        styleButton(clearBtn, new Color(108, 117, 125));

        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        controlPanel.add(taskInput, BorderLayout.NORTH);
        controlPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Status Bar at the very bottom
        statusLabel = new JLabel("Tasks: " + taskModel.size());
        statusLabel.setBorder(new EmptyBorder(5, 30, 15, 25));
        statusLabel.setForeground(Color.GRAY);

        mainFooter.add(controlPanel, BorderLayout.CENTER);
        mainFooter.add(statusLabel, BorderLayout.SOUTH);
        add(mainFooter, BorderLayout.SOUTH);

        // --- Logic ---
        addBtn.addActionListener(e -> addTask());
        taskInput.addActionListener(e -> addTask());

        deleteBtn.addActionListener(e -> {
            int[] indices = taskList.getSelectedIndices();
            for (int i = indices.length - 1; i >= 0; i--) taskModel.remove(indices[i]);
            updateUIState();
        });

        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Clear all tasks?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                taskModel.clear();
                updateUIState();
            }
        });
    }

    private void addTask() {
        String text = taskInput.getText().trim();
        if (!text.isEmpty()) {
            taskModel.addElement("• " + text);
            taskInput.setText("");
            updateUIState();
        }
    }

    private void updateUIState() {
        statusLabel.setText("Tasks: " + taskModel.size());
        saveTasks();
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void saveTasks() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < taskModel.size(); i++) writer.println(taskModel.getElementAt(i));
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void loadTasks() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) taskModel.addElement(scanner.nextLine());
        } catch (FileNotFoundException ignored) {}
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        SwingUtilities.invokeLater(() -> new ProfessionalTodo().setVisible(true));
    }
}