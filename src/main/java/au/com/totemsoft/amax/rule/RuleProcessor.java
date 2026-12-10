package au.com.totemsoft.amax.rule;

import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.List;

import org.springframework.cache.Cache.ValueWrapper;
import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.AbstractProcessor;
import au.com.totemsoft.amax.dao.CacheDao;
import au.com.totemsoft.amax.dao.EntityNotFoundException;
import au.com.totemsoft.amax.expression.EvaluateService;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.RuleInputEvent;
import au.com.totemsoft.amax.tool.KeyProducer;
import au.com.totemsoft.amax.tool.JsonHelper;

@Component
public class RuleProcessor extends AbstractProcessor<RuleEvent> {

    private final JsonHelper jsonHelper;
    private final KeyProducer keyProducer;
    private final EvaluateService evaluateService;
    private final CacheDao cacheDao;

    public RuleProcessor(
            JsonHelper jsonHelper,
            KeyProducer keyProducer,
            EvaluateService evaluateService,
            CacheDao cacheDao) {
        super("Rule Processor");
        this.jsonHelper = jsonHelper;
        this.keyProducer = keyProducer;
        this.evaluateService = evaluateService;
        this.cacheDao = cacheDao;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onEvent(RuleEvent event, long sequence, boolean endOfBatch) throws Exception {
        trace(event, sequence, endOfBatch);
        final long ruleId = event.getId();
        // check if rule dependencies are complete
        Key ekEvent = event.getKey();
        if (ekEvent == null) {
            store(event, sequence, endOfBatch);
            return;
        }
        // store event/dependent
        store(ekEvent, sequence, endOfBatch);
        // now we can proceed with evaluation
        if (endOfBatch) {
            ValueWrapper value = cacheDao.getRuleKeyStore().get(ruleId);
            List<Key> eks = (List<Key>) value.get();
            evaluateService.evaluate(event, eks);
        }
    }

    private void store(RuleEvent event, long sequence, boolean endOfBatch) throws Exception {
        trace(event, sequence, endOfBatch);
        //
        final long ruleId = event.getId();
        cacheDao.getRuleStore().put(ruleId, event);
        // request for dependent data
        List<RuleInputEvent> inputs = event.getInputs();
        if (inputs.isEmpty()) {
            //return;
            throw new EntityNotFoundException(event, RuleInputEvent.class);
        }
        final Context context = event.getContext();
        // pre-load caches
        /*List<Key> eks = */cacheDao.findByRule(event, context);
        //
        CharBuffer[] keys = new CharBuffer[inputs.size()];
        int i = 0;
        for (RuleInputEvent item : inputs) {
            //log(item, i, false);
            Key ek = Key.builder()
                .id(item.getKeyId())
                .context(context)
                .build();
            ek.setParamType(item.getParamType());
            keys[i++] = jsonHelper.toCharBuffer(ek);
        }
        keyProducer.onData(keys);
    }

    @SuppressWarnings("unchecked")
    private void store(Key event, long sequence, boolean endOfBatch) throws Exception {
        debug(event, sequence, endOfBatch);
        if (event.getSeriesData() != null) debug(event.getSeriesData(), sequence, endOfBatch);
        final Context context = event.getContext();
        final long ruleId = context.getRuleId();
        final ValueWrapper value = cacheDao.getRuleKeyStore().get(ruleId);
        final List<Key> keys;
        if (value == null) {
            keys = new ArrayList<>();
            cacheDao.getRuleKeyStore().put(ruleId, keys);
        }
        else {
            keys = (List<Key>) value.get();
        }
        if (!keys.contains(event)) {
            keys.add(event);
        }
        else {
            int idx = keys.indexOf(event);
            //Key eventCached = keys.get(idx);
            keys.set(idx, event);
        }
    }

}
