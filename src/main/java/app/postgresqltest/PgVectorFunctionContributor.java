package app.postgresqltest;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.FunctionContributor;

public class PgVectorFunctionContributor implements FunctionContributor {
    @Override
    public void contributeFunctions(FunctionContributions functionContributions) {
        functionContributions.getFunctionRegistry()
            .registerPattern(
                "calculate_match_score",
                "LEAST(100, GREATEST(0, ROUND(((?1 <#> cast(?2 as vector)) * -1) / ?3 * 100)))",
                functionContributions.getTypeConfiguration().getBasicTypeRegistry().resolve(org.hibernate.type.StandardBasicTypes.INTEGER)
            );
    }
}
