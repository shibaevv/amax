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
// mvn clean test -Dtest=au.com.totemsoft.amax.IteratorTest
//
@Sql(scripts = "classpath:iterator.sql")
@Sql(scripts = "classpath:truncate.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@Transactional
class IteratorTest extends AbstractTest {

    // #ITR( #TMPL( #T1 ), #SUM( #INCL( #W1 ) ) )
    private final long[] ruleIds = {1};

    IteratorTest(JsonHelper jsonHelper, RuleProducer ruleProducer) {
        super(jsonHelper, ruleProducer);
    }

    @Test
    void test() throws IOException {
        runRule(ruleIds);
        // wait until rule processing finish (or debug activities)
        System.in.read();
    }

}
