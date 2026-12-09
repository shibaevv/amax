package au.com.totemsoft.amax;

import java.io.IOException;
import java.nio.CharBuffer;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.locks.LockSupport;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.fasterxml.jackson.core.JsonProcessingException;

import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.tool.JsonHelper;
import au.com.totemsoft.amax.tool.RuleProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

//
// mvn clean test -Dtest=au.com.totemsoft.amax.RuleEventTest
//
@SpringJUnitConfig(locations = {"classpath:spring/ruleEvent.test.xml"})
@Sql(scripts = "classpath:ruleEvent.sql")
//@ActiveProfiles(profiles = "")
@RequiredArgsConstructor
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Log4j2
class RuleEventTest {

    @Value("${db.url}")
    private String dbUrl;

    private final JsonHelper jsonHelper;
    private final RuleProducer ruleProducer;

    private final long[] ruleIds = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12};
    //private final long[] ruleIds = {1, 2, 3};
    //private final long[] ruleIds = {12};

    private Date latestDate() {
        final LocalDate date = LocalDate.now().minusDays(1);
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    @BeforeEach
    public void before() {
        log.info("dbUrl: {}", dbUrl);
    }

    @Test
    //@ParameterizedTest
    //@ValueSource(longs = ruleIds)
    public final void test() throws IOException {
        runRule(ruleIds);
        //runRuleBatch(ruleIds);
        // wait until rule processing finish (or debug activities)
        System.in.read();
    }

    /** feed rules one by one */
    private void runRule(long... ruleIds) throws JsonProcessingException {
        for (long ruleId : ruleIds) {
            final Context context = Context.builder()
                .date(latestDate())
                .ruleId(ruleId)
                .build();
            final RuleEvent event = RuleEvent.builder()
                .id(ruleId)
                .context(context)
                .build();
            ruleProducer.onData(jsonHelper.toCharBuffer(event));
            LockSupport.parkNanos(100_000_000);
        }
    }

    /** feed rules as batch */
    @SuppressWarnings("unused")
    private void runRuleBatch(long... ruleIds) throws JsonProcessingException {
        final CharBuffer[] rules = new CharBuffer[ruleIds.length];
        int i = 0;
        for (long ruleId : ruleIds) {
            final Context context = Context.builder()
                .date(latestDate())
                .ruleId(ruleId)
                .build();
            final RuleEvent event = RuleEvent.builder()
                .id(ruleId)
                .context(context)
                .build();
            rules[i++] = jsonHelper.toCharBuffer(event);
        }
        // FIXME: process ONLY 2 rules, others lost somewhere...
        ruleProducer.onData(rules); // feed rules as batch
    }

}
