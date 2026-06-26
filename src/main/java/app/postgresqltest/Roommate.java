package app.postgresqltest;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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

    @Column
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 3)
    private float[] pattern;

    public Roommate(String name, float[] pattern) {
        this.name = name;
        this.pattern = pattern;
    }
}
