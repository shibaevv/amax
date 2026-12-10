package au.com.totemsoft.amax.tool;

import java.nio.CharBuffer;

import org.springframework.stereotype.Component;

import com.lmax.disruptor.RingBuffer;

import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.translator.KeyTranslator;

/**
 * publishing messages is via the Event Publisher/Event Translator portion of
 * the API
 */
@Component
public class KeyProducer {

    private final RingBuffer<Key> ringBuffer;
    private final KeyTranslator translator;

    public KeyProducer(KeyDisruptor disruptor, KeyTranslator translator) {
        this.ringBuffer = disruptor.getRingBuffer();
        this.translator = translator;
    }

    /** publishing messages is via the Event Publisher/Event Translator */
    public void onData(CharBuffer... values) {
        if (values.length == 0) {
            return; // throw ???
        }
        if (values.length == 1) {
            ringBuffer.publishEvent(translator, values[0]);
        } else {
            ringBuffer.publishEvents(translator, values);
        }
    }

}
