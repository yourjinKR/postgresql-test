package app.postgresqltest;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "roommate_vectors")
@Getter
@Setter
@NoArgsConstructor
public class RoommateVector {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 실무 도메인처럼 멤버와 1:1 관계를 맺습니다.
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @Column
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 3)
    private float[] pattern;

    public RoommateVector(Member member, float[] pattern) {
        this.member = member;
        this.pattern = pattern;
    }
}
