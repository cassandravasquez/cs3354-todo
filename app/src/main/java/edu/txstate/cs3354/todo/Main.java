package edu.txstate.cs3354.todo;

import edu.txstate.cs3354.todo.model.Task;
import edu.txstate.cs3354.todo.storage.TaskRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    // Warm palette (yellow + brown)
    private static final Color CREAM = new Color(0xFF, 0xF8, 0xE1);   // #FFF8E1
    private static final Color BUTTER = new Color(0xF7, 0xE6, 0xA2);  // #F7E6A2
    private static final Color HONEY  = new Color(0xEE, 0xD3, 0x7A);  // #EED37A
    private static final Color BROWN  = new Color(0x5A, 0x3E, 0x2B);  // #5A3E2B
    private static final Color BROWN_2= new Color(0x70, 0x4B, 0x34);  // #704B34

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setTheme();

            JFrame frame = new JFrame("CS 3354 - ToDo List");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(850, 540);
            frame.setLocationRelativeTo(null);

            // File saving location
            Path dataFile = Paths.get("data", "tasks.tsv");
            TaskRepository repo = new TaskRepository(dataFile);

            DefaultListModel<Task> activeModel = new DefaultListModel<>();
            DefaultListModel<Task> completedModel = new DefaultListModel<>();
            JList<Task> activeList = new JList<>(activeModel);
            JList<Task> completedList = new JList<>(completedModel);

            styleList(activeList);
            styleList(completedList);

            Runnable refresh = () -> {
                activeModel.clear();
                completedModel.clear();
                for (Task t : repo.getAll()) {
                    if (t.isCompleted()) completedModel.addElement(t);
                    else activeModel.addElement(t);
                }
            };
            refresh.run();

            // Header bar (title)
            JLabel title = new JLabel("  CS 3354 — ToDo List");
            title.setFont(new Font("SansSerif", Font.BOLD, 18));
            title.setForeground(CREAM);
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(BROWN);
            header.setBorder(new EmptyBorder(10, 10, 10, 10));
            header.add(title, BorderLayout.WEST);

            // Top: input + add
            JTextField taskField = new JTextField();
            taskField.setFont(new Font("SansSerif", Font.PLAIN, 14));
            taskField.setBackground(CREAM);
            taskField.setForeground(BROWN);
            taskField.setCaretColor(BROWN);

            JButton addButton = new JButton("Add");
            stylePrimaryButton(addButton);

            Runnable addTask = () -> {
                String text = taskField.getText().trim();
                if (text.isEmpty()) return;
                repo.add(Task.create(text));
                taskField.setText("");
                taskField.requestFocusInWindow();
                refresh.run();
            };
            addButton.addActionListener(e -> addTask.run());
            taskField.addActionListener(e -> addTask.run());

            JPanel inputRow = new JPanel(new BorderLayout(10, 10));
            inputRow.setBackground(CREAM);
            inputRow.setBorder(new EmptyBorder(10, 10, 10, 10));

            JLabel newTaskLabel = new JLabel("New task:");
            newTaskLabel.setForeground(BROWN);
            newTaskLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

            inputRow.add(newTaskLabel, BorderLayout.WEST);
            inputRow.add(taskField, BorderLayout.CENTER);
            inputRow.add(addButton, BorderLayout.EAST);

            // Active tab
            JButton editActive = new JButton("Edit");
            JButton deleteActive = new JButton("Delete");
            JButton markCompleted = new JButton("Mark Completed");
            styleSecondaryButton(editActive);
            styleDangerButton(deleteActive);
            stylePrimaryButton(markCompleted);

            editActive.addActionListener(e -> {
                Task selected = activeList.getSelectedValue();
                if (selected == null) {
                    beep(frame, "Select a task first.");
                    return;
                }
                String newTitle = JOptionPane.showInputDialog(frame, "Edit task:", selected.getTitle());
                if (newTitle == null) return;
                newTitle = newTitle.trim();
                if (newTitle.isEmpty()) return;
                selected.setTitle(newTitle);
                repo.save();
                refresh.run();
            });

            deleteActive.addActionListener(e -> {
                Task selected = activeList.getSelectedValue();
                if (selected == null) {
                    beep(frame, "Select a task first.");
                    return;
                }
                int ok = JOptionPane.showConfirmDialog(frame, "Delete this task?\n\n" + selected.getTitle(),
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (ok != JOptionPane.YES_OPTION) return;
                repo.delete(selected);
                refresh.run();
            });

            markCompleted.addActionListener(e -> {
                Task selected = activeList.getSelectedValue();
                if (selected == null) {
                    beep(frame, "Select a task first.");
                    return;
                }
                selected.setCompleted(true);
                repo.save();
                refresh.run();
            });

            JPanel activeButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            activeButtons.setBackground(CREAM);
            activeButtons.add(editActive);
            activeButtons.add(deleteActive);
            activeButtons.add(markCompleted);

            JPanel activePanel = new JPanel(new BorderLayout(10, 10));
            activePanel.setBackground(CREAM);
            activePanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            activePanel.add(wrapTitledScroll(activeList, "Active Tasks"), BorderLayout.CENTER);
            activePanel.add(activeButtons, BorderLayout.SOUTH);

            // Completed tab
            JButton editCompleted = new JButton("Edit");
            JButton deleteCompleted = new JButton("Delete");
            JButton markActive = new JButton("Mark Active");
            styleSecondaryButton(editCompleted);
            styleDangerButton(deleteCompleted);
            stylePrimaryButton(markActive);

            editCompleted.addActionListener(e -> {
                Task selected = completedList.getSelectedValue();
                if (selected == null) {
                    beep(frame, "Select a task first.");
                    return;
                }
                String newTitle = JOptionPane.showInputDialog(frame, "Edit task:", selected.getTitle());
                if (newTitle == null) return;
                newTitle = newTitle.trim();
                if (newTitle.isEmpty()) return;
                selected.setTitle(newTitle);
                repo.save();
                refresh.run();
            });

            deleteCompleted.addActionListener(e -> {
                Task selected = completedList.getSelectedValue();
                if (selected == null) {
                    beep(frame, "Select a task first.");
                    return;
                }
                int ok = JOptionPane.showConfirmDialog(frame, "Delete this task?\n\n" + selected.getTitle(),
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                if (ok != JOptionPane.YES_OPTION) return;
                repo.delete(selected);
                refresh.run();
            });

            markActive.addActionListener(e -> {
                Task selected = completedList.getSelectedValue();
                if (selected == null) {
                    beep(frame, "Select a task first.");
                    return;
                }
                selected.setCompleted(false);
                repo.save();
                refresh.run();
            });

            JPanel completedButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            completedButtons.setBackground(CREAM);
            completedButtons.add(editCompleted);
            completedButtons.add(deleteCompleted);
            completedButtons.add(markActive);

            JPanel completedPanel = new JPanel(new BorderLayout(10, 10));
            completedPanel.setBackground(CREAM);
            completedPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            completedPanel.add(wrapTitledScroll(completedList, "Completed Tasks"), BorderLayout.CENTER);
            completedPanel.add(completedButtons, BorderLayout.SOUTH);

            // Tabs
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Active", activePanel);
            tabs.addTab("Completed", completedPanel);

            // Status bar
            JLabel savingLabel = new JLabel("  Saving to: " + dataFile.toAbsolutePath());
            savingLabel.setForeground(CREAM);
            JPanel status = new JPanel(new BorderLayout());
            status.setBackground(BROWN);
            status.setBorder(new EmptyBorder(6, 6, 6, 6));
            status.add(savingLabel, BorderLayout.WEST);

            // Layout
            JPanel center = new JPanel(new BorderLayout());
            center.setBackground(CREAM);
            center.add(inputRow, BorderLayout.NORTH);
            center.add(tabs, BorderLayout.CENTER);

            frame.setLayout(new BorderLayout());
            frame.add(header, BorderLayout.NORTH);
            frame.add(center, BorderLayout.CENTER);
            frame.add(status, BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }

    private static void setTheme() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}

        // These help Nimbus lean into our palette
        UIManager.put("control", CREAM);
        UIManager.put("info", CREAM);
        UIManager.put("nimbusLightBackground", CREAM);
        UIManager.put("text", BROWN);
        UIManager.put("nimbusBase", BROWN_2);
        UIManager.put("nimbusBlueGrey", new Color(0xD8, 0xC7, 0x9A)); // warm grey
        UIManager.put("nimbusFocus", HONEY);
    }

    private static JScrollPane wrapTitledScroll(JList<?> list, String title) {
        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xD0, 0xB8, 0x84)),
                title
        ));
        sp.getViewport().setBackground(CREAM);
        return sp;
    }

    private static void styleList(JList<Task> list) {
        list.setBackground(CREAM);
        list.setForeground(BROWN);
        list.setSelectionBackground(HONEY);
        list.setSelectionForeground(BROWN);
        list.setFont(new Font("SansSerif", Font.PLAIN, 14));

        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel c = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setBorder(new EmptyBorder(8, 10, 8, 10));
                if (!isSelected) {
                    // subtle alternating rows
                    c.setBackground(index % 2 == 0 ? CREAM : BUTTER);
                    c.setForeground(BROWN);
                }
                return c;
            }
        });
    }

    private static void stylePrimaryButton(JButton b) {
        styleButtonBase(b);
        b.setBackground(BROWN);
        b.setForeground(CREAM);
    }

    private static void styleSecondaryButton(JButton b) {
        styleButtonBase(b);
        b.setBackground(new Color(0xE6, 0xD6, 0xA8));
        b.setForeground(BROWN);
    }

    private static void styleDangerButton(JButton b) {
        styleButtonBase(b);
        b.setBackground(new Color(0xC8, 0x6A, 0x4A)); // warm red-brown
        b.setForeground(CREAM);
    }

    private static void styleButtonBase(JButton b) {
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.setOpaque(true);
    }

    private static void beep(Component parent, String msg) {
        Toolkit.getDefaultToolkit().beep();
        JOptionPane.showMessageDialog(parent, msg, "Oops", JOptionPane.INFORMATION_MESSAGE);
    }
}
