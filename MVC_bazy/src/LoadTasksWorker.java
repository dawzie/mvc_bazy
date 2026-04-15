import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

class LoadTasksWorker extends SwingWorker<List<Task>, Void> {
    private final DefaultTableModel model;
    private final JLabel status;
    private final JButton button;

    public LoadTasksWorker(DefaultTableModel model, JLabel status, JButton button) {
        this.model = model;
        this.status = status;
        this.button = button;
    }

    @Override
    protected List<Task> doInBackground() throws Exception {
        Thread.sleep(4000);
        List<Task> list = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/tasks_db", "root", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM tasks")) {

            while (rs.next()) {
                list.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getBoolean("is_done")
                ));
            }
        }
        return list;
    }

    @Override
    protected void done() {
        try {
            List<Task> tasks = get();
            model.setRowCount(0);
            for (Task t : tasks) {
                model.addRow(new Object[]{t.id, t.title, t.description, t.isDone});
            }
            status.setText("Gotowe. Wczytano " + tasks.size() + " zadań.");
        } catch (Exception e) {
            status.setText("Błąd");
        }
        button.setEnabled(true);
    }
}
