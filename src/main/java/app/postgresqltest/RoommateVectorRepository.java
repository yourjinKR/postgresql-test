package app.postgresqltest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoommateVectorRepository extends JpaRepository<RoommateVector, Long> {
    
    // 네이티브 쿼리에서 JOIN을 사용하여 계산은 Vector(roommate_vectors)로 하되,
    // 결과 반환은 실제 도메인 객체인 Member 엔티티로 바로 받아오는 가장 아름다운 쿼리입니다.
    @Query(value = "SELECT m.* FROM members m " +
                   "JOIN roommate_vectors v ON m.id = v.member_id " +
                   "ORDER BY (v.pattern <#> cast(:preference as vector)) * -1 DESC LIMIT 10", 
           nativeQuery = true)
    List<Member> findTopMatchingMembers(@Param("preference") String preference);
}
