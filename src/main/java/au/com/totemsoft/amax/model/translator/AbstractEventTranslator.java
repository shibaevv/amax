package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Optional;

import com.lmax.disruptor.EventTranslatorOneArg;

import lombok.extern.log4j.Log4j2;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Log4j2
/*public*/ abstract class AbstractEventTranslator<T> implements EventTranslatorOneArg<T, CharBuffer> {

    private static final String MESSAGE = "[Thread #{}]:{}, {}, {}";

    private String toString(Optional<CharBuffer> data) {
        return data.isPresent() ? new String(data.get().array()) : "{}";
    }

    protected void trace(T event, long sequence, Optional<CharBuffer> data) {
        log.trace(MESSAGE, Thread.currentThread().getId(), sequence, event, toString(data));
    }

    protected void debug(T event, long sequence, Optional<CharBuffer> data) {
        log.debug(MESSAGE, Thread.currentThread().getId(), sequence, event, toString(data));
    }

    protected void info(T event, long sequence, Optional<CharBuffer> data) {
        log.info(MESSAGE, Thread.currentThread().getId(), sequence, event, toString(data));
    }

}
