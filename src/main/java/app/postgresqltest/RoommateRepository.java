package app.postgresqltest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoommateRepository extends JpaRepository<Roommate, Long> {
    
    // Using cast to vector is still needed in native queries because standard SQL arrays aren't vectors.
    // However, since we are returning Entity, Hibernate handles the ResultSet mapping automatically.
    @Query(value = "SELECT * FROM spring_roommates ORDER BY (pattern <#> cast(:preference as vector)) * -1 DESC LIMIT 10", nativeQuery = true)
    List<Roommate> findTopMatches(@Param("preference") String preference);
}
