import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:social_network.db";

    public DatabaseManager() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {

            // Таблица для истории просмотров
            String sql = "CREATE TABLE IF NOT EXISTS viewed_posts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "post_id INTEGER NOT NULL, " +
                    "viewed_at TEXT NOT NULL)";
            stmt.execute(sql);

        } catch (SQLException e) {
            System.out.println("Ошибка инициализации БД: " + e.getMessage());
        }
    }

    public void addViewedPost(int postId) {
        String sql = "INSERT INTO viewed_posts(post_id, viewed_at) VALUES(?, datetime('now'))";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, postId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Ошибка добавления просмотра: " + e.getMessage());
        }
    }

    public List<Integer> getViewedPostIds() {
        List<Integer> viewedIds = new ArrayList<>();
        String sql = "SELECT post_id FROM viewed_posts ORDER BY viewed_at DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                viewedIds.add(rs.getInt("post_id"));
            }
        } catch (SQLException e) {
            System.out.println("Ошибка получения истории: " + e.getMessage());
        }

        return viewedIds;
    }
}

