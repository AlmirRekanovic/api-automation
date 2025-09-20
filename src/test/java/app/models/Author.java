package app.models;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Author {
    private int id;
    private String firstName;
    private String lastName;
}
