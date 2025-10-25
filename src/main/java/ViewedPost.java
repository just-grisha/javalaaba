public class ViewedPost {
    private int id;
    private int postId;
    private String viewedAt;

    // конструкторы, геттеры, сеттеры
    public ViewedPost() {}

    public ViewedPost(int postId, String viewedAt) {
        this.postId = postId;
        this.viewedAt = viewedAt;
    }

    // геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPostId() { return postId; }
    public void setPostId(int postId) { this.postId = postId; }

    public String getViewedAt() { return viewedAt; }
    public void setViewedAt(String viewedAt) { this.viewedAt = viewedAt; }
}

