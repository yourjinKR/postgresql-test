package app.postgresqltest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoommateRepository extends JpaRepository<Roommate, Long> {
    
    // Native Query for dot product matching
    @Query(value = "SELECT * FROM spring_roommates ORDER BY (pattern <#> cast(:preference as vector)) * -1 DESC LIMIT 10", nativeQuery = true)
    List<Roommate> findTopMatches(@Param("preference") String preference);
}
