import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

    public class TaskManagerApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Task Manager");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 400);

            DefaultTableModel model = new DefaultTableModel(
                    new String[]{"ID", "Title", "Description", "Done"}, 0);
            JTable table = new JTable(model);

            JButton loadBtn = new JButton("Wczytaj Zadania");
            JButton addBtn = new JButton("Dodaj Zadanie");
            JLabel status = new JLabel("Status");

            JTextField titleField = new JTextField(10);
            JTextField descField = new JTextField(10);

            loadBtn.addActionListener(e -> {
                status.setText("Ładowanie danych... Proszę czekać.");
                loadBtn.setEnabled(false);
                new LoadTasksWorker(model, status, loadBtn).execute();
            });

            addBtn.addActionListener(e -> {
                new AddTaskWorker(titleField.getText(), descField.getText(), status, () -> {
                    loadBtn.setEnabled(false);
                    new LoadTasksWorker(model, status, loadBtn).execute();
                }).execute();
            });

            JPanel top = new JPanel();
            top.add(loadBtn);

            JPanel addPanel = new JPanel();
            addPanel.add(new JLabel("Title"));
            addPanel.add(titleField);
            addPanel.add(new JLabel("Desc"));
            addPanel.add(descField);
            addPanel.add(addBtn);

            frame.setLayout(new BorderLayout());
            frame.add(top, BorderLayout.NORTH);
            frame.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel bottom = new JPanel(new BorderLayout());
            bottom.add(addPanel, BorderLayout.CENTER);
            bottom.add(status, BorderLayout.SOUTH);

            frame.add(bottom, BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }
}