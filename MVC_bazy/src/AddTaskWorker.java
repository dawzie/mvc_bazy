import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

class AddTaskWorker extends SwingWorker<Boolean, Void> {
    private final String title;
    private final String desc;
    private final JLabel status;
    private final Runnable refresh;

    public AddTaskWorker(String title, String desc, JLabel status, Runnable refresh) {
        this.title = title;
        this.desc = desc;
        this.status = status;
        this.refresh = refresh;
    }

    @Override
    protected Boolean doInBackground() {
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/tasks_db", "root", "");
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO tasks(title, description, is_done) VALUES(?,?,?)")) {

            ps.setString(1, title);
            ps.setString(2, desc);
            ps.setBoolean(3, false);
            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void done() {
        try {
            if (get()) {
                status.setText("Dodano zadanie");
                refresh.run();
            } else {
                status.setText("Błąd zapisu");
            }
        } catch (Exception e) {
            status.setText("Błąd");
        }
    }
}
