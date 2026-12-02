package au.com.totemsoft.amax.rule;

import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.AbstractProcessor;
import au.com.totemsoft.amax.model.BatchStore;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.LongCharBufferPair;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.RuleProducer;
import au.com.totemsoft.amax.tool.SeriesDataProducer;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class ExposureKeyProcessor extends AbstractProcessor<ExposureKeyEvent> {

    private final ObjectMapper objectMapper;
    private final RuleProducer ruleProducer;
    private final SeriesDataProducer seriesDataProducer;
    private BatchStore batchStore = new BatchStore();

    public ExposureKeyProcessor(
            ObjectMapper objectMapper,
            @Qualifier("ruleProducer") RuleProducer ruleProducer,
            SeriesDataProducer seriesDataProducer) {
        super("ExposureKey Processor");
        this.objectMapper = objectMapper;
        this.ruleProducer = ruleProducer;
        this.seriesDataProducer = seriesDataProducer;
    }

    @Override
    public void onEvent(ExposureKeyEvent event, long sequence, boolean endOfBatch) throws Exception {
        final Long keyId = event.getId();
        final Context context = event.getContext();
        final Date date = context.getDate();
        final Long ruleId = event.getRuleId();
        // constant
        if (keyId == null) {
            trace(event, sequence, endOfBatch);
            //batchStore.put(ruleId, new LongCharBufferPair(keyId, RuleEvent.toCharBuffer(new RuleEvent(ruleId, event))));
            return;
        }
        //
        // feed event back to rule processor (has to wrap it as RuleEvent)
        if (event.getSeriesData() == null) {
            trace(event, sequence, endOfBatch);
            RuleEvent r = RuleEvent.builder()
                .id(ruleId)
                .exposureKey(event)
                .build();
            String s = objectMapper.writeValueAsString(r);
            batchStore.put(ruleId, new LongCharBufferPair(keyId,
                CharBuffer.allocate(s.length()).put(s)
            ));
            if (CollectionUtils.isNotEmpty(event.getChildren())) {
                for (ExposureKeyEvent item : event.getChildren()) {
                    r = RuleEvent.builder()
                        .id(ruleId)
                        .exposureKey(item)
                        .build();
                    s = objectMapper.writeValueAsString(r);
                    batchStore.put(ruleId, new LongCharBufferPair(keyId,
                        CharBuffer.allocate(s.length()).put(s)
                    ));
                }
            }
            if (endOfBatch) {
                List<CharBuffer> values = new ArrayList<>();
                for (LongCharBufferPair item : batchStore.get(ruleId)) {
                    final Long key = item.getKey();
                    //final CharBuffer data = item.getValue();
                    //log.info("[Thread #{}]:{}, {}", Thread.currentThread().getId(), key, new String(data.array()));
                    // constant
                    if (key == null) {
                        continue;
                    }
                    final SeriesDataEvent outputSd = SeriesDataEvent.builder()
                        .keyId(key)
                        .date(date)
                        //.currency(outputEk.getCurrency())
                        .build();
                    outputSd.setRuleId(ruleId);
                    outputSd.setContext(context);
                    //info(outputSd, sequence, endOfBatch);
                    s = objectMapper.writeValueAsString(outputSd);
                    values.add(CharBuffer.allocate(s.length()).put(s));
                }
                seriesDataProducer.onData(values.toArray(new CharBuffer[0]));
            }
        }
        else {
            // copy seriesData (stored in dependent)
            List<LongCharBufferPair> items = batchStore.get(ruleId);
            for (LongCharBufferPair item : items) {
                RuleEvent r = objectMapper.readValue(new String(item.getValue().array()), RuleEvent.class);
                ExposureKeyEvent ek = r.getExposureKey();
                if (keyId.equals(ek.getId())) {
                    SeriesDataEvent sd = event.getSeriesData();
                    if (sd != null && sd.getId() != null) {
                        ek.setSeriesData(sd);
                    }
                    String s = objectMapper.writeValueAsString(r);
                    item.setValue(
                        CharBuffer.allocate(s.length()).put(s)
                    );
                    //log(ek, sequence, endOfBatch);
                    break;
                }
            }
            if (endOfBatch) {
                items = batchStore.remove(ruleId);
                CharBuffer[] exposureKeys = new CharBuffer[items.size()];
                int i = 0;
                for (LongCharBufferPair item : items) {
                    exposureKeys[i++] = item.getValue();
                }
                ruleProducer.onData(exposureKeys);
            }
        }
    }

}
