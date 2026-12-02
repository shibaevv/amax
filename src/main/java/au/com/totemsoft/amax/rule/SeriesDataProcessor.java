package au.com.totemsoft.amax.rule;

import java.nio.CharBuffer;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.AbstractProcessor;
import au.com.totemsoft.amax.model.BatchStore;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.LongCharBufferPair;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.ExposureKeyProducer;

@Component
public class SeriesDataProcessor extends AbstractProcessor<SeriesDataEvent> {

    private final ObjectMapper objectMapper;
    private final ExposureKeyProducer exposureKeyProducer;
    private BatchStore batchStore = new BatchStore();

    public SeriesDataProcessor(
            ObjectMapper objectMapper,
            ExposureKeyProducer exposureKeyProducer) {
        super("SeriesData Processor");
        this.objectMapper = objectMapper;
        this.exposureKeyProducer = exposureKeyProducer;
    }

    @Override
    public void onEvent(SeriesDataEvent event, long sequence, boolean endOfBatch) throws Exception {
        final Context context = event.getContext();
        final Long ruleId = event.getRuleId();
        final Long keyId = event.getKeyId();
        // non-empty object
        if (event.getId() != null/* && event.getId() > 0L*/) {
            trace(event, sequence, endOfBatch);
            //
            // feed event back to exposureKey processor (has to wrap it as ExposureKeyEvent)
            ExposureKeyEvent wrapper = ExposureKeyEvent.builder()
                .id(keyId)
                .ruleId(ruleId)
                .context(context)
                .build();
            wrapper.setSeriesData(event);
            String s = objectMapper.writeValueAsString(wrapper);
            batchStore.put(ruleId, new LongCharBufferPair(keyId,
                CharBuffer.allocate(s.length()).put(s)
            ));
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
                exposureKeyProducer.onData(data);
            }
            else {
                // no data found
                ExposureKeyEvent wrapper = ExposureKeyEvent.builder()
                    .id(keyId)
                    .ruleId(ruleId)
                    .context(context)
                    .build();
                wrapper.setSeriesData(event);
                String s = objectMapper.writeValueAsString(wrapper);
                exposureKeyProducer.onData(CharBuffer.allocate(s.length()).put(s));
            }
        }
    }

}
