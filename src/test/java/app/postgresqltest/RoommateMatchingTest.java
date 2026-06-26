package app.postgresqltest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.Arrays;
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

        // 2. 룸메이트 데이터 삽입 (문자열이 아닌 순수 float 배열 사용!)
        roommateRepository.save(new Roommate("깔끔이", new float[]{1f, 1f, 0f}));
        roommateRepository.save(new Roommate("시끌이", new float[]{0f, 0f, 1f}));
        roommateRepository.save(new Roommate("완벽남", new float[]{1f, 1f, 1f}));

        // 3. 나의 선호도 벡터 매칭 (검색 파라미터는 문자열 포맷 사용)
        System.out.println("=== 매칭 시작 ===");
        List<Roommate> matches = roommateRepository.findTopMatches("[1, 2, 0]");

        // 4. 검증 및 결과 출력
        assertThat(matches).isNotEmpty();
        System.out.println("=== 1등 룸메이트 후보 ===");
        System.out.println("이름: " + matches.get(0).getName());
        System.out.println("패턴: " + Arrays.toString(matches.get(0).getPattern())); // float[] 이므로 Arrays.toString 사용

        assertThat(matches.get(0).getName()).isIn("깔끔이", "완벽남");
    }
}
