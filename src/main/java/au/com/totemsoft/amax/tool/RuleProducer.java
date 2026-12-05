package au.com.totemsoft.amax.tool;

import java.nio.CharBuffer;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.lmax.disruptor.RingBuffer;

import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.translator.RuleEventTranslator;
import lombok.extern.log4j.Log4j2;

/**
 * publishing messages is via the Event Publisher/Event Translator portion of the API
 */
@Component
@Log4j2
public class RuleProducer {

    private final RingBuffer<RuleEvent> ringBuffer;
    private final RuleEventTranslator translator;

    public RuleProducer(
            @Qualifier("ruleDisruptor") RuleDisruptor disruptor,
            RuleEventTranslator translator) {
        this.ringBuffer = disruptor.getRingBuffer();
        this.translator = translator;
    }

    /** publishing messages is via the Event Publisher/Event Translator */
    public void onData(CharBuffer... values) {
        if (values.length == 0) {
            return; // throw ???
        }
        if (values.length == 1) {
            if (!ringBuffer.tryPublishEvent(translator, values[0])) {
                log.error("Failed to publish: {}", values[0]);
            }
        } else {
            if (!ringBuffer.tryPublishEvents(translator, values)) {
                log.error("Failed to publish: {}", values);
            }
        }
    }

}
