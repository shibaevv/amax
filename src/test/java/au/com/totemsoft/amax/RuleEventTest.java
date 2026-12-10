package au.com.totemsoft.amax;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;

import au.com.totemsoft.amax.tool.JsonHelper;
import au.com.totemsoft.amax.tool.RuleProducer;

//
// mvn clean test -Dtest=au.com.totemsoft.amax.RuleEventTest
//
@Sql(scripts = "classpath:ruleEvent.sql")
class RuleEventTest extends AbstractTest {

    private final long[] ruleIds = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
    //private final long[] ruleIds = {1, 2, 3};
    //private final long[] ruleIds = {12};

    RuleEventTest(JsonHelper jsonHelper, RuleProducer ruleProducer) {
        super(jsonHelper, ruleProducer);
    }

    @Test
    public final void test() throws IOException {
        runRule(ruleIds);
        //runRuleBatch(ruleIds);
        // wait until rule processing finish (or debug activities)
        System.in.read();
    }

}
