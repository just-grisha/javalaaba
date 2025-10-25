import java.sql.*;

public class DatabaseViewer {
    private static final String DB_URL = "jdbc:sqlite:social_network.db";
    
    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("=== СТРУКТУРА БАЗЫ ДАННЫХ ===");
            System.out.println("Таблица: viewed_posts");
            System.out.println("Поля:");
            System.out.println("  - id (INTEGER PRIMARY KEY AUTOINCREMENT)");
            System.out.println("  - post_id (INTEGER NOT NULL) - ID просмотренного поста");
            System.out.println("  - viewed_at (TEXT NOT NULL) - время просмотра");
            System.out.println();
            
            System.out.println("=== СОДЕРЖИМОЕ ТАБЛИЦЫ ===");
            String sql = "SELECT * FROM viewed_posts ORDER BY viewed_at DESC";
            ResultSet rs = stmt.executeQuery(sql);
            
            int count = 0;
            while (rs.next()) {
                count++;
                int id = rs.getInt("id");
                int postId = rs.getInt("post_id");
                String viewedAt = rs.getString("viewed_at");
                
                System.out.println("Запись " + count + ":");
                System.out.println("  ID записи: " + id);
                System.out.println("  ID поста: " + postId);
                System.out.println("  Время просмотра: " + viewedAt);
                System.out.println();
            }
            
            if (count == 0) {
                System.out.println("Таблица пуста - посты еще не просматривались");
            } else {
                System.out.println("Всего записей: " + count);
            }
            
        } catch (SQLException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}

