package au.com.totemsoft.amax;

import java.nio.CharBuffer;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.locks.LockSupport;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.fasterxml.jackson.core.JsonProcessingException;

import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.tool.JsonHelper;
import au.com.totemsoft.amax.tool.RuleProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@SpringJUnitConfig(locations = {"classpath:spring/amax.test.xml"})
@RequiredArgsConstructor
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@Log4j2
abstract class AbstractTest {

    @Value("${db.url}")
    private String dbUrl;

    private final JsonHelper jsonHelper;
    private final RuleProducer ruleProducer;

    @BeforeEach
    protected void before() {
        log.info("dbUrl: {}", dbUrl);
    }

    private Date latestDate() {
        final LocalDate date = LocalDate.now().minusDays(1);
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /** feed rules one by one */
    protected void runRule(long... ruleIds) throws JsonProcessingException {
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
    protected void runRuleBatch(long... ruleIds) throws JsonProcessingException {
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
