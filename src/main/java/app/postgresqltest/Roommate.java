package app.postgresqltest;

import com.pgvector.PGvector;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.ColumnTransformer;

@Entity
@Table(name = "spring_roommates")
@Getter
@Setter
@NoArgsConstructor
public class Roommate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(columnDefinition = "vector(3)")
    @ColumnTransformer(write = "?::vector", read = "pattern::text")
    private String pattern;

    public Roommate(String name, String pattern) {
        this.name = name;
        this.pattern = pattern;
    }
}
