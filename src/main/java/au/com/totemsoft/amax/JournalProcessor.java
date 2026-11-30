package au.com.totemsoft.amax;

import org.springframework.stereotype.Component;

@Component
//@Scope(scopeName = ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class JournalProcessor<T> extends AbstractProcessor<T> {

    public JournalProcessor() {
        super("Journal message");
    }

    @Override
    public void onEvent(T event, long sequence, boolean endOfBatch) throws Exception {
        debug(event, sequence, endOfBatch);
    }

}
