package gr.groundhoppping.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BlogAdapter extends RecyclerView.Adapter<BlogAdapter.PostViewHolder> {

    public interface OnPostClickListener {
        void onPostClick(BlogPost post);
    }

    private List<BlogPost> posts;
    private final OnPostClickListener listener;

    public BlogAdapter(List<BlogPost> posts, OnPostClickListener listener) {
        this.posts = posts;
        this.listener = listener;
    }

    public void submitPosts(List<BlogPost> newPosts) {
        this.posts = newPosts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PostViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blog_post, parent, false);
        return new PostViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PostViewHolder holder, int position) {
        holder.bind(posts.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    static class PostViewHolder extends RecyclerView.ViewHolder {
        private final TextView date;
        private final TextView title;
        private final TextView excerpt;

        PostViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.txt_post_date);
            title = itemView.findViewById(R.id.txt_post_title);
            excerpt = itemView.findViewById(R.id.txt_post_excerpt);
        }

        void bind(BlogPost post, OnPostClickListener listener) {
            date.setText(post.dateDisplay);
            title.setText(post.title);
            excerpt.setText(post.excerpt);
            itemView.setOnClickListener(v -> listener.onPostClick(post));
        }
    }
}
