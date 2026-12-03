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
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.rule.ExposureKeyProcessor;
import au.com.totemsoft.amax.rule.RulePostProcessor;
import au.com.totemsoft.amax.rule.RuleProcessor;
import au.com.totemsoft.amax.rule.SeriesDataProcessor;
import au.com.totemsoft.amax.tool.ExposureKeyDisruptor;
import au.com.totemsoft.amax.tool.JsonHelper;
import au.com.totemsoft.amax.tool.RuleDisruptor;
import au.com.totemsoft.amax.tool.RuleProducer;
import au.com.totemsoft.amax.tool.SeriesDataDisruptor;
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

    //private final DataSource dataSource;
    //private final RuleEventDao ruleEventDao;

    private final JsonHelper jsonHelper;

    private final JournalProcessor<RuleEvent> journalRuleProcessor;
    private final JournalProcessor<ExposureKeyEvent> journalExposureKeyProcessor;
    private final JournalProcessor<SeriesDataEvent> journalSerieDataProcessor;

    private final RuleDisruptor ruleDisruptor;
    private final RuleProducer ruleProducer;
    private final RuleProcessor ruleProcessor;

    private final ExposureKeyDisruptor exposureKeyDisruptor;
    private final ExposureKeyProcessor exposureKeyProcessor;

    private final SeriesDataDisruptor seriesDataDisruptor;
    private final SeriesDataProcessor seriesDataProcessor;

    private final RuleDisruptor outputRuleDisruptor;
    private final RulePostProcessor rulePostProcessor;

    // #SUM( #I1, #I2 ), #MULT( #I1, #I2 )
    private final long[] ruleIds = {1L, 2L};

    private Date latestDate() {
        final LocalDate date = LocalDate.now().minusDays(1);
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void before() {
        log.info("dbUrl: {}", dbUrl);

        // Connect the handler(s)
        ruleDisruptor
            .handleEventsWith(journalRuleProcessor)
            //.then(replicatorProcessor)
            //.then(unmarshallerProcessor)
            .then(ruleProcessor)
            ;

        exposureKeyDisruptor
            .handleEventsWith(journalExposureKeyProcessor)
            .then(exposureKeyProcessor)
            ;
 
        seriesDataDisruptor
            .handleEventsWith(journalSerieDataProcessor)
            .then(seriesDataProcessor)
            ;

        outputRuleDisruptor
            .handleEventsWith(journalRuleProcessor)
            //.then(marshallerProcessor)
            .then(rulePostProcessor)
            ;

        // Start the disruptor(s), starts all threads running (start in reverse order ???)
        outputRuleDisruptor.start();
        seriesDataDisruptor.start();
        exposureKeyDisruptor.start();
        ruleDisruptor.start();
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

    // feed rules one by one
    private void runRule(long... ruleIds) throws JsonProcessingException {
        for (long ruleId : ruleIds) {
            final Context context = Context.builder()
                .date(latestDate())
                .ruleId(ruleId)
                .build();
            RuleEvent event = RuleEvent.builder()
                .id(ruleId)
                .context(context)
                .build();
            ruleProducer.onData(jsonHelper.toCharBuffer(event));
            LockSupport.parkNanos(1);
        }
    }

    // feed rules as batch
    private void runRuleBatch(long... ruleIds) throws JsonProcessingException {
        CharBuffer[] rules = new CharBuffer[ruleIds.length];
        int i = 0;
        for (long ruleId : ruleIds) {
            final Context context = Context.builder()
                .date(latestDate())
                .ruleId(ruleId)
                .build();
            RuleEvent event = RuleEvent.builder()
                .id(ruleId)
                .context(context)
                .build();
            rules[i++] = jsonHelper.toCharBuffer(event);
        }
        ruleProducer.onData(rules); // feed rules as batch
        LockSupport.parkNanos(1);
    }

}
