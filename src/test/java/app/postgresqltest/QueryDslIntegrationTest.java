package app.postgresqltest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class QueryDslIntegrationTest {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RoommateVectorRepository vectorRepository;

    @Autowired
    private RoommateMatchQueryRepository queryRepository;

    @Test
    @Transactional
    void testQueryDslScoreMatching() {
        vectorRepository.deleteAll();
        memberRepository.deleteAll();

        // 1. 데이터 세팅 (나이 다르게 설정)
        Member myProfile = memberRepository.save(new Member("나(테스트기준)", 25)); // 조회자 본인
        Member member1 = memberRepository.save(new Member("완전똑같음", 25));
        Member member2 = memberRepository.save(new Member("조금다름", 22)); // 나이가 어림 (필터링 대상)
        Member member3 = memberRepository.save(new Member("완전다름", 27));

        vectorRepository.save(new RoommateVector(myProfile, new float[]{1f, 1f, 1f}));
        vectorRepository.save(new RoommateVector(member1, new float[]{1f, 1f, 1f})); // 내적 3 -> 점수 100점
        vectorRepository.save(new RoommateVector(member2, new float[]{1f, 1f, 0f})); // 내적 2 -> 점수 67점
        vectorRepository.save(new RoommateVector(member3, new float[]{0f, 0f, 0f})); // 내적 0 -> 점수 0점

        // 2. QueryDSL 매칭 조회!
        // 나의 기준 벡터 = "[1, 1, 1]", maxRawScore = 3.0, 최소 나이 = 24살 이상만 검색
        double maxRawScore = 3.0;
        List<MatchResultDto> matches = queryRepository.findBestRoommates(myProfile.getId(), "[1, 1, 1]", maxRawScore, 24);

        // 3. 결과 출력 및 검증
        System.out.println("=== QueryDSL 결과 ===");
        for (MatchResultDto dto : matches) {
            System.out.println("이름: " + dto.getName() + " | 점수: " + dto.getScore() + "점");
        }

        // 검증 1: 본인은 제외되어야 함
        assertThat(matches).extracting(MatchResultDto::getName).doesNotContain("나(테스트기준)");
        
        // 검증 2: 나이가 22살인 '조금다름'은 필터링되어 없어야 함
        assertThat(matches).extracting(MatchResultDto::getName).doesNotContain("조금다름");

        // 검증 3: 1등은 '완전똑같음' 이고 100점이어야 함
        assertThat(matches.get(0).getName()).isEqualTo("완전똑같음");
        assertThat(matches.get(0).getScore()).isEqualTo(100);
        
        // 검증 4: 2등은 '완전다름' 이고 0점이어야 함
        assertThat(matches.get(1).getName()).isEqualTo("완전다름");
        assertThat(matches.get(1).getScore()).isEqualTo(0);
    }
}
