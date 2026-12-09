package gr.groundhoppping.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.ArrayList;
import java.util.List;

import gr.groundhoppping.app.data.ApiConfig;
import gr.groundhoppping.app.data.BlogRepository;

/** Shows recent posts from the groundhopping.gr blog; tapping one opens it in-app. */
public class BlogActivity extends AppCompatActivity {

    private List<BlogPost> allPosts = new ArrayList<>();
    private BlogAdapter adapter;
    private TextView emptyState;
    private SwipeRefreshLayout swipeRefresh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog);

        emptyState = findViewById(R.id.txt_empty_state);
        emptyState.setText(R.string.loading_posts);
        emptyState.setVisibility(View.VISIBLE);

        RecyclerView recyclerView = findViewById(R.id.recycler_posts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BlogAdapter(allPosts, this::openPost);
        recyclerView.setAdapter(adapter);

        swipeRefresh = findViewById(R.id.swipe_refresh);
        swipeRefresh.setColorSchemeResources(R.color.brand_orange);
        swipeRefresh.setOnRefreshListener(this::loadPosts);

        findViewById(R.id.nav_radar).setOnClickListener(v -> {
            Intent intent = new Intent(BlogActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.nav_map).setOnClickListener(v -> {
            Intent intent = new Intent(BlogActivity.this, MapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
        findViewById(R.id.nav_guide).setOnClickListener(v -> {
            Intent intent = new Intent(BlogActivity.this, GuideActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPosts();
    }

    private void loadPosts() {
        BlogRepository.loadRecentPosts(new BlogRepository.Callback() {
            @Override
            public void onSuccess(List<BlogPost> posts) {
                swipeRefresh.setRefreshing(false);
                allPosts = posts;
                adapter.submitPosts(posts);
                if (posts.isEmpty()) {
                    emptyState.setText(R.string.no_posts_found);
                }
                emptyState.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onFailure(Exception error) {
                swipeRefresh.setRefreshing(false);
                String message = describeLoadError(error);
                if (allPosts.isEmpty()) {
                    emptyState.setText(message);
                    emptyState.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(BlogActivity.this, message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private String describeLoadError(Exception error) {
        String cause = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
        return getString(R.string.load_posts_error_format, ApiConfig.BASE_URL, cause);
    }

    private void openPost(BlogPost post) {
        Intent intent = new Intent(this, BlogPostDetailActivity.class);
        intent.putExtra(BlogPostDetailActivity.EXTRA_POST_ID, post.id);
        intent.putExtra(BlogPostDetailActivity.EXTRA_TITLE, post.title);
        intent.putExtra(BlogPostDetailActivity.EXTRA_LINK, post.link);
        startActivity(intent);
    }
}
