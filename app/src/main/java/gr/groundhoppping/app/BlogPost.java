package gr.groundhoppping.app;

/** A single post from the groundhopping.gr blog. */
public class BlogPost {

    public final int id;
    public final String title;
    public final String excerpt;
    public final String dateDisplay;
    public final String link;

    public BlogPost(int id, String title, String excerpt, String dateDisplay, String link) {
        this.id = id;
        this.title = title;
        this.excerpt = excerpt;
        this.dateDisplay = dateDisplay;
        this.link = link;
    }
}
