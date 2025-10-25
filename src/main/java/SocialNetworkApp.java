import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class SocialNetworkApp extends JFrame {
    private ApiService apiService;
    private DatabaseManager dbManager;

    private DefaultListModel<Post> postListModel;
    private JList<Post> postList;
    private JTextArea postDetailArea;
    private JLabel statusLabel;
    private JButton refreshButton;
    private JButton viewHistoryButton;

    public SocialNetworkApp() {
        apiService = new ApiService();
        dbManager = new DatabaseManager();
        initializeUI();
        loadPosts();
    }

    private void initializeUI() {
        setTitle("Мини Social Network Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Основная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Панель управления
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("Обновить посты");
        viewHistoryButton = new JButton("История просмотров");
        statusLabel = new JLabel("Готово к работе");

        controlPanel.add(refreshButton);
        controlPanel.add(viewHistoryButton);
        controlPanel.add(statusLabel);

        // Левая панель - список постов
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(300, 0));

        postListModel = new DefaultListModel<>();
        postList = new JList<>(postListModel);
        postList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(postList);

        leftPanel.add(new JLabel("Список постов:"), BorderLayout.NORTH);
        leftPanel.add(listScrollPane, BorderLayout.CENTER);

        // Правая панель - детали поста
        JPanel rightPanel = new JPanel(new BorderLayout());
        postDetailArea = new JTextArea();
        postDetailArea.setEditable(false);
        postDetailArea.setLineWrap(true);
        postDetailArea.setWrapStyleWord(true);
        JScrollPane detailScrollPane = new JScrollPane(postDetailArea);

        rightPanel.add(new JLabel("Детали поста:"), BorderLayout.NORTH);
        rightPanel.add(detailScrollPane, BorderLayout.CENTER);

        // Разделение панелей
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.3);

        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);

        add(mainPanel);

        // Обработчики событий
        setupEventHandlers();
    }

    private void setupEventHandlers() {
        refreshButton.addActionListener(e -> loadPosts());

        viewHistoryButton.addActionListener(e -> showViewHistory());

        postList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Post selectedPost = postList.getSelectedValue();
                if (selectedPost != null) {
                    showPostDetails(selectedPost);
                }
            }
        });
    }

    private void loadPosts() {
        statusLabel.setText("Загрузка постов...");

        SwingWorker<List<Post>, Void> worker = new SwingWorker<List<Post>, Void>() {
            @Override
            protected List<Post> doInBackground() throws Exception {
                return apiService.getAllPosts();
            }

            @Override
            protected void done() {
                try {
                    List<Post> posts = get();
                    postListModel.clear();
                    for (Post post : posts) {
                        postListModel.addElement(post);
                    }
                    statusLabel.setText("Загружено постов: " + posts.size());
                } catch (Exception ex) {
                    statusLabel.setText("Ошибка загрузки: " + ex.getMessage());
                    JOptionPane.showMessageDialog(SocialNetworkApp.this,
                            "Ошибка при загрузке постов: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    private void showPostDetails(Post post) {
        statusLabel.setText("Загрузка деталей поста " + post.getId() + "...");

        SwingWorker<Post, Void> worker = new SwingWorker<Post, Void>() {
            @Override
            protected Post doInBackground() throws Exception {
                // Сохраняем в историю просмотров
                dbManager.addViewedPost(post.getId());
                return apiService.getPostById(post.getId());
            }

            @Override
            protected void done() {
                try {
                    Post detailedPost = get();
                    String details = "ID: " + detailedPost.getId() + "\n" +
                            "User ID: " + detailedPost.getUserId() + "\n" +
                            "Title: " + detailedPost.getTitle() + "\n\n" +
                            "Content:\n" + detailedPost.getBody();
                    postDetailArea.setText(details);
                    statusLabel.setText("Пост " + detailedPost.getId() + " загружен");
                } catch (Exception ex) {
                    statusLabel.setText("Ошибка загрузки деталей");
                    JOptionPane.showMessageDialog(SocialNetworkApp.this,
                            "Ошибка при загрузке деталей поста: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    private void showViewHistory() {
        List<Integer> viewedIds = dbManager.getViewedPostIds();

        if (viewedIds.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "История просмотров пуста",
                    "История", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder history = new StringBuilder("История просмотров:\n\n");
        for (Integer id : viewedIds) {
            history.append("Пост ID: ").append(id).append("\n");
        }

        JOptionPane.showMessageDialog(this,
                history.toString(),
                "История просмотров", JOptionPane.INFORMATION_MESSAGE);
    }
}

