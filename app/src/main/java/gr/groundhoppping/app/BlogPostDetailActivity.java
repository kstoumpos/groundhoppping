package gr.groundhoppping.app;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import gr.groundhoppping.app.data.BlogRepository;

/** Shows one blog post's full content in-app, without leaving to the browser. */
public class BlogPostDetailActivity extends AppCompatActivity {

    public static final String EXTRA_POST_ID = "extra_post_id";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_LINK = "extra_link";

    private String link;
    private TextView statusText;
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_post_detail);

        int postId = getIntent().getIntExtra(EXTRA_POST_ID, -1);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        link = getIntent().getStringExtra(EXTRA_LINK);
        if (postId < 0 || link == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.txt_title)).setText(title != null ? title : "");
        statusText = findViewById(R.id.txt_status);
        webView = findViewById(R.id.web_view);
        webView.getSettings().setJavaScriptEnabled(false);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_open_in_browser).setOnClickListener(v -> openInBrowser());

        ImageView back = findViewById(R.id.btn_back);
        ImageViewCompat.setImageTintList(back, ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.cream)));
        ImageView openInBrowser = findViewById(R.id.btn_open_in_browser);
        ImageViewCompat.setImageTintList(openInBrowser, ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.cream)));

        loadPost(postId);
    }

    private void loadPost(int postId) {
        BlogRepository.loadPostContent(postId, new BlogRepository.ContentCallback() {
            @Override
            public void onSuccess(String contentHtml) {
                webView.loadDataWithBaseURL(link, wrapHtml(contentHtml), "text/html", "UTF-8", null);
                statusText.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(Exception error) {
                String cause = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
                statusText.setText(getString(R.string.load_post_error_format, cause));
                statusText.setOnClickListener(v -> openInBrowser());
            }
        });
    }

    private void openInBrowser() {
        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
    }

    private String wrapHtml(String bodyHtml) {
        return "<html><head>"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<style>"
                + "body{background-color:#15293F;color:#EDE3C8;font-family:sans-serif;"
                + "font-size:16px;line-height:1.5;padding:16px;margin:0;}"
                + "a{color:#D9692B;}"
                + "img{max-width:100%;height:auto;border-radius:8px;}"
                + "h1,h2,h3{color:#EDE3C8;}"
                + "</style>"
                + "</head><body>" + bodyHtml + "</body></html>";
    }
}
