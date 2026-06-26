package app.postgresqltest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DomainIntegrationTest {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RoommateVectorRepository vectorRepository;

    @Test
    @Transactional
    void testDomainMatching() {
        // 기존 데이터 정리
        vectorRepository.deleteAll();
        memberRepository.deleteAll();

        // 1. 일반 회원 가입 (RDB 데이터)
        Member member1 = memberRepository.save(new Member("깔끔이", 25));
        Member member2 = memberRepository.save(new Member("시끌이", 22));
        Member member3 = memberRepository.save(new Member("완벽남", 27));

        // 2. 룸메이트 프로필 등록 (별도 분리된 벡터 엔티티에 저장)
        vectorRepository.save(new RoommateVector(member1, new float[]{1f, 1f, 0f}));
        vectorRepository.save(new RoommateVector(member2, new float[]{0f, 0f, 1f}));
        vectorRepository.save(new RoommateVector(member3, new float[]{1f, 1f, 1f}));

        // 3. 매칭 조회!
        // 쿼리 파라미터는 문자열 "[1, 2, 0]"을 던져주지만, 결과는 Member 엔티티로 받아옵니다.
        System.out.println("=== 추천 룸메이트 결과 ===");
        List<Member> matches = vectorRepository.findTopMatchingMembers("[1, 2, 0]");

        // 4. 결과 검증 및 출력
        for (int i = 0; i < matches.size(); i++) {
            Member m = matches.get(i);
            System.out.println((i + 1) + "등: " + m.getName() + " (나이: " + m.getAge() + ")");
        }

        assertThat(matches).isNotEmpty();
        // 1등은 [1,1,0] 인 깔끔이이거나 [1,1,1] 인 완벽남 중 하나가 되어야 함.
        assertThat(matches.get(0).getName()).isIn("깔끔이", "완벽남");
    }
}
