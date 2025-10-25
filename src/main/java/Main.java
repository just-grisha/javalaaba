import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            // Устанавливаем красивый внешний вид
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new SocialNetworkApp().setVisible(true);
        });
    }
}
