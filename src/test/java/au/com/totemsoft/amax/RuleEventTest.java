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
// mvn clean test -Dtest=au.com.totemsoft.amax.RuleEventTest
//
@Sql(scripts = "classpath:ruleEvent.sql")
@Sql(scripts = "classpath:truncate.sql", executionPhase = ExecutionPhase.AFTER_TEST_METHOD)
@DirtiesContext(classMode = ClassMode.AFTER_EACH_TEST_METHOD)
@Transactional
class RuleEventTest extends AbstractTest {

    private final long[] ruleIds = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
    //private final long[] ruleIds = {1, 2, 3};
    //private final long[] ruleIds = {12};

    RuleEventTest(JsonHelper jsonHelper, RuleProducer ruleProducer) {
        super(jsonHelper, ruleProducer);
    }

    @Test
    void test() throws IOException {
        runRule(ruleIds);
        //runRuleBatch(ruleIds);
        // wait until rule processing finish (or debug activities)
        System.in.read();
    }

}
