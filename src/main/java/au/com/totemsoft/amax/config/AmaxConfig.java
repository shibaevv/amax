package au.com.totemsoft.amax.config;

import javax.annotation.PostConstruct;

import org.springframework.context.annotation.Configuration;

import au.com.totemsoft.amax.JournalProcessor;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.rule.KeyProcessor;
import au.com.totemsoft.amax.rule.RulePostProcessor;
import au.com.totemsoft.amax.rule.RuleProcessor;
import au.com.totemsoft.amax.rule.SeriesDataProcessor;
import au.com.totemsoft.amax.tool.KeyDisruptor;
import au.com.totemsoft.amax.tool.RuleDisruptor;
import au.com.totemsoft.amax.tool.SeriesDataDisruptor;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AmaxConfig {

    private final JournalProcessor<RuleEvent> journalRuleProcessor;
    private final JournalProcessor<Key> journalKeyProcessor;
    private final JournalProcessor<SeriesDataEvent> journalSerieDataProcessor;

    private final RuleDisruptor ruleDisruptor;
    private final RuleProcessor ruleProcessor;

    private final KeyDisruptor keyDisruptor;
    private final KeyProcessor keyProcessor;

    private final SeriesDataDisruptor seriesDataDisruptor;
    private final SeriesDataProcessor seriesDataProcessor;

    private final RuleDisruptor outputRuleDisruptor;
    private final RulePostProcessor rulePostProcessor;

    /** Connect the handlers */
    @PostConstruct
    void init() {
        ruleDisruptor
            .handleEventsWith(journalRuleProcessor)
            //.then(replicatorProcessor)
            //.then(unmarshallerProcessor)
            .then(ruleProcessor);

        keyDisruptor
            .handleEventsWith(journalKeyProcessor)
            .then(keyProcessor);
 
        seriesDataDisruptor
            .handleEventsWith(journalSerieDataProcessor)
            .then(seriesDataProcessor);

        outputRuleDisruptor
            .handleEventsWith(journalRuleProcessor)
            //.then(marshallerProcessor)
            .then(rulePostProcessor);

        // Start the disruptors, starts all threads running (start in reverse order)
        outputRuleDisruptor.start();
        seriesDataDisruptor.start();
        keyDisruptor.start();
        ruleDisruptor.start();
    }

}
