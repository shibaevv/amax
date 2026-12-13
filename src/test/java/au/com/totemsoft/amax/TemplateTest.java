package au.com.totemsoft.amax;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;
import org.springframework.transaction.annotation.Transactional;

import au.com.totemsoft.amax.tool.JsonHelper;
import au.com.totemsoft.amax.tool.RuleProducer;

//
// mvn clean test -Dtest=au.com.totemsoft.amax.TemplateTest
//
@Sql(scripts = "classpath:template.sql")
@Sql(scripts = "classpath:truncate.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@Transactional
class TemplateTest extends AbstractTest {

    // #SUM( #INCL( #W1 ) )
    // #MULT( #TMPL( #T1 ), 0.5 )
    private final long[] ruleIds = {1, 2};

    TemplateTest(JsonHelper jsonHelper, RuleProducer ruleProducer) {
        super(jsonHelper, ruleProducer);
    }

    @Test
    void test() throws IOException {
        runRule(ruleIds);
        // wait until rule processing finish (or debug activities)
        System.in.read();
    }

}
