package au.com.totemsoft.amax.dao.impl;

import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;

import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import au.com.totemsoft.amax.dao.CacheDao;
import au.com.totemsoft.amax.dao.KeyRepository;
import au.com.totemsoft.amax.dao.SeriesDataRepository;
import au.com.totemsoft.amax.dao.cache.NamedCache.KeyCache;
import au.com.totemsoft.amax.dao.cache.NamedCache.RuleEventCache;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.model.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Repository
@RequiredArgsConstructor
@Log4j2
public class CacheDaoImpl implements CacheDao {

    private final CacheManager cacheManager;

    private Cache ruleStore; // <Long::ruleId, RuleEvent>
    private Cache ruleKeyStore; // <Long::ruleId, List<Key>>

    private final KeyRepository keyRepository;
    private final SeriesDataRepository seriesDataRepository;

    @PostConstruct
    private void init() {
        this.ruleStore = cacheManager.getCache(RuleEventCache.findById);
        this.ruleKeyStore = cacheManager.getCache(KeyCache.findByRuleId);
    }

    @Override
    public Cache getRuleStore() {
        return ruleStore;
    }

    @Override
    public Cache getRuleKeyStore() {
        return ruleKeyStore;
    }

    /** pre-load/cache key(s) and data */
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    @Override
    public List<Key> findByRule(RuleEvent event, Context context) {
        final long ruleId = event.getId();
        List<Key> keys = keyRepository.findByRuleId(ruleId);
        log.trace("[Thread {}] findByRule({}): {}", Thread.currentThread().getId(), ruleId, keys);
        if (!keys.isEmpty()) {
            /*List<SeriesDataEvent> data = */seriesDataRepository.findByRuleId(ruleId, context.getDate());
        }
        return keys;
    }

    /** pre-load/cache key(s) and data */
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    @Override
    public List<Key> findByWildcard(Key key, Context context) {
        final String alias = key.getAlias();
        final String wildcard = updateWildcard(alias);
        //log.info("findByWildcard: alias={}, wildcard={}", alias, wildcard);
        if (wildcard == null) {
            return Collections.emptyList();
        }
        List<Key> result = keyRepository.findByWildcard(wildcard);
        //log.info("findByWildcard({}): result={}", wildcard, result);
        if (!result.isEmpty()) {
            //List<SeriesDataEvent> data = 
            seriesDataRepository.findByWildcard(wildcard, context.getDate());
            //log.info("findByWildcard({}): result={}", wildcard, data);
        }
        return result;
    }

    /**
     * @return null if not wildcard
     */
    private String updateWildcard(String name) {
        final String WILDCARD_SQL = "%";
        final String WILDCARD_SQL_PRESERVE = "[" + WILDCARD_SQL + "]";
        // just to be safe
        if (!StringUtils.contains(name, Tag.WILDCARD_TAG)) {
            return null;
        }
        // encode '%' character() for sql like criteria
        if (StringUtils.contains(name, WILDCARD_SQL)) {
            name = name.replace(WILDCARD_SQL, WILDCARD_SQL_PRESERVE);
        }
        name = name.replace(Tag.WILDCARD_TAG, WILDCARD_SQL);
        return name;
    }

}
