package app.models;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Book {
    private int id;
    private String title;
    private String description;
    private int pageCount;
    private String excerpt;
    private String publishDate;
}
