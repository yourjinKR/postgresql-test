package app.postgresqltest;

import com.pgvector.PGvector;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RoommateMatchingTest {

    @Autowired
    private RoommateRepository roommateRepository;

    @Test
    void testVectorMatching() {
        // 1. 기존 데이터 초기화
        roommateRepository.deleteAll();

        // 2. 룸메이트 데이터 삽입
        roommateRepository.save(new Roommate("깔끔이", "[1, 1, 0]"));
        roommateRepository.save(new Roommate("시끌이", "[0, 0, 1]"));
        roommateRepository.save(new Roommate("완벽남", "[1, 1, 1]"));

        // 3. 나의 선호도 벡터 [1, 2, 0] 매칭 (청결 1배, 비흡연 2배)
        System.out.println("=== 매칭 시작 ===");
        List<Roommate> matches = roommateRepository.findTopMatches("[1, 2, 0]");

        // 4. 검증 및 결과 출력
        assertThat(matches).isNotEmpty();
        System.out.println("=== 1등 룸메이트 후보 ===");
        System.out.println("이름: " + matches.get(0).getName());
        System.out.println("패턴: " + matches.get(0).getPattern());

        // 깔끔이나 완벽남이 1등으로 나와야 함 (둘 다 3점으로 동일하므로 순서는 보장 안됨)
        assertThat(matches.get(0).getName()).isIn("깔끔이", "완벽남");
    }
}
