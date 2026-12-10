package au.com.totemsoft.amax.rule;

import java.nio.CharBuffer;
import java.util.List;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.AbstractProcessor;
import au.com.totemsoft.amax.model.BatchStore;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.LongCharBufferPair;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.KeyProducer;
import au.com.totemsoft.amax.tool.JsonHelper;

@Component
public class SeriesDataProcessor extends AbstractProcessor<SeriesDataEvent> {

    private final JsonHelper jsonHelper;
    private final KeyProducer keyProducer;
    private final BatchStore batchStore;

    public SeriesDataProcessor(
            JsonHelper jsonHelper,
            KeyProducer keyProducer) {
        super("SeriesData Processor");
        this.jsonHelper = jsonHelper;
        this.keyProducer = keyProducer;
        this.batchStore = new BatchStore();
    }

    @Override
    public void onEvent(SeriesDataEvent event, long sequence, boolean endOfBatch) throws Exception {
        final Context context = event.getContext();
        final Long ruleId = context.getRuleId();
        final Long keyId = event.getKeyId();
        // non-empty object
        if (event.getId() != null/* && event.getId() > 0L*/) {
            trace(event, sequence, endOfBatch);
            //
            // feed event back to key processor (has to wrap it as Key)
            Key wrapper = Key.builder()
                .id(keyId)
                .context(context)
                .build();
            wrapper.setSeriesData(event);
            batchStore.put(ruleId, new LongCharBufferPair(keyId, jsonHelper.toCharBuffer(wrapper)));
        }
        //
        if (endOfBatch) {
            List<LongCharBufferPair> items = batchStore.remove(ruleId);
            if (items != null && !items.isEmpty()) {
                CharBuffer[] data = new CharBuffer[items.size()];
                int i = 0;
                for (LongCharBufferPair item : items) {
                    data[i++] = item.getValue();
                }
                keyProducer.onData(data);
            }
            else {
                // no data found
                Key wrapper = Key.builder()
                    .id(keyId)
                    .context(context)
                    .build();
                wrapper.setSeriesData(event);
                keyProducer.onData(jsonHelper.toCharBuffer(wrapper));
            }
        }
    }

}
