package au.com.totemsoft.amax.dao;

import java.util.List;

import org.springframework.cache.Cache;

import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.RuleEvent;

public interface CacheDao {

    Cache getRuleStore();
    Cache getRuleKeyStore();

    List<Key> findByRule(RuleEvent event, Context context);
    List<Key> findByWildcard(Key event, Context context);

}
