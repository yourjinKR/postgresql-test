package app.postgresqltest;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MatchResultDto {
    private Long memberId;
    private String name;
    private Integer score;
}
