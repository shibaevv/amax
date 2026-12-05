package au.com.totemsoft.amax.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * TODO: data in this Map to be modified ONLY from RuleProcessor thread.
 * Before rule can be evaluated we need to collect all required dependent items, eg inputs, seriesData, etc
 */
public class BatchStore extends HashMap<Long, List<LongCharBufferPair>> {

    private static final long serialVersionUID = 672720688319502492L;

    public synchronized void put(Long ruleId, LongCharBufferPair value) {
        final List<LongCharBufferPair> items = getOrDefault(ruleId, new ArrayList<>());
        if (items.isEmpty()) {
            put(ruleId, items);
        }
        if (items.contains(value)) {
            //items.set(items.indexOf(value), value);
        }
        else {
            items.add(value);
        }
    }

}
