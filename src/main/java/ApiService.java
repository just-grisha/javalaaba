import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class ApiService {
    private static final String BASE_URL = "https://jsonplaceholder.typicode.com/posts";
    private Gson gson = new Gson();

    public List<Post> getAllPosts() throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(BASE_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int status = connection.getResponseCode();
            if (status != 200) {
                throw new RuntimeException("HTTP error: " + status);
            }

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();

            Type postListType = new TypeToken<List<Post>>(){}.getType();
            return gson.fromJson(content.toString(), postListType);

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public Post getPostById(int id) throws Exception {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(BASE_URL + "/" + id);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            int status = connection.getResponseCode();
            if (status != 200) {
                throw new RuntimeException("HTTP error: " + status);
            }

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();

            return gson.fromJson(content.toString(), Post.class);

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

