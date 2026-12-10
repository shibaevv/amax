package au.com.totemsoft.amax;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;

import au.com.totemsoft.amax.tool.JsonHelper;
import au.com.totemsoft.amax.tool.RuleProducer;

//
// mvn clean test -Dtest=au.com.totemsoft.amax.TemplateTest
//
@Sql(scripts = "classpath:template.sql")
class TemplateTest extends AbstractTest {

    // #SUM( #INCL( #W1 ) )
    // #ITR( #TMPL( #T1 ), #SUM( #INCL( #W1 ) ) )
    //private final long[] ruleIds = {1, 2};
    private final long[] ruleIds = {1};

    TemplateTest(JsonHelper jsonHelper, RuleProducer ruleProducer) {
        super(jsonHelper, ruleProducer);
    }

    @Test
    public final void test() throws IOException {
        runRule(ruleIds);
        // wait until rule processing finish (or debug activities)
        System.in.read();
    }

}
