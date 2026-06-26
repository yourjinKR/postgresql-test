package app.postgresqltest;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

import static app.postgresqltest.QRoommateVector.roommateVector;
import static app.postgresqltest.QMember.member;

@Repository
@RequiredArgsConstructor
public class RoommateMatchQueryRepository {

    private final JPAQueryFactory queryFactory;

    public List<MatchResultDto> findBestRoommates(Long requesterId, String criteriaVector, double maxRawScore, Integer minAge) {
        
        // 커스텀 함수(calculate_match_score) 호출. Q클래스의 pattern과 파라미터 전달.
        NumberExpression<Integer> matchScoreExpr = Expressions.numberTemplate(Integer.class,
                "function('calculate_match_score', {0}, {1}, {2})",
                roommateVector.pattern,
                criteriaVector,
                maxRawScore);

        return queryFactory
                .select(Projections.constructor(MatchResultDto.class,
                        member.id,
                        member.name,
                        matchScoreExpr.as("score")
                ))
                .from(roommateVector)
                .join(roommateVector.member, member)
                // 본인은 제외 (requesterId)
                .where(member.id.ne(requesterId),
                       // 동적 필터링 예시: 최소 나이가 주어졌다면 적용
                       minAge != null ? member.age.goe(minAge) : null)
                // 점수 기준 내림차순 정렬
                .orderBy(matchScoreExpr.desc())
                .limit(10)
                .fetch();
    }
}
