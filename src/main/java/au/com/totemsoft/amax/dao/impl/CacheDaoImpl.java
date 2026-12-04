package au.com.totemsoft.amax.dao.impl;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import au.com.totemsoft.amax.dao.CacheDao;
import au.com.totemsoft.amax.dao.ExposureKeyRepository;
import au.com.totemsoft.amax.dao.SeriesDataRepository;
import au.com.totemsoft.amax.dao.cache.NamedCache.ExposureKeyEventCache;
import au.com.totemsoft.amax.dao.cache.NamedCache.RuleEventCache;
import au.com.totemsoft.amax.expression.PerformanceAccess;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.TagGroupEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Repository
//@Transactional(propagation = Propagation.REQUIRED, readOnly = true)
@RequiredArgsConstructor
@Log4j2
public class CacheDaoImpl implements CacheDao {

    private final CacheManager cacheManager;

    private Cache ruleStore; // <Long::ruleId, RuleEvent>
    private Cache ruleExposureKeyStore; // <Long::ruleId, List<ExposureKeyEvent>>

    private final ExposureKeyRepository exposureKeyRepository;
    private final SeriesDataRepository seriesDataRepository;

    @Override
    public Cache getCache(String name) {
        return cacheManager.getCache(name);
    }

    @Override
    public Cache getRuleStore() {
        if (ruleStore == null) {
            this.ruleStore = getCache(RuleEventCache.findById);
        }
        return ruleStore;
    }

    @Override
    public Cache getRuleExposureKeyStore() {
        if (ruleExposureKeyStore == null) {
            this.ruleExposureKeyStore = getCache(ExposureKeyEventCache.findByRuleId);
        }
        return ruleExposureKeyStore;
    }

    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    @PerformanceAccess(message = "pre-load caches: ")
    @Override
    public List<ExposureKeyEvent> findByRule(RuleEvent event, Context context) {
        final long ruleId = event.getId();
        List<ExposureKeyEvent> exposureKeys = exposureKeyRepository.findByRuleId(ruleId);
        log.trace("[Thread {}] findByRule({}): {}", Thread.currentThread().getId(), ruleId, exposureKeys);
        if (!exposureKeys.isEmpty()) {
            /*List<SeriesDataEvent> data = */seriesDataRepository.findByRuleId(ruleId, context.getDate());
        }
        return exposureKeys;
    }

    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    @PerformanceAccess(message = "pre-load caches: ")
    @Override
    public List<ExposureKeyEvent> findByWildcard(ExposureKeyEvent event, Context context) {
        final String name = event.getName();
        final String wildcard = updateWildcard(name);
        if (wildcard == null) {
            return Collections.emptyList();
        }
        log.trace("[Thread {}] findByWildcard({})", Thread.currentThread().getId(), wildcard);
        List<ExposureKeyEvent> result = exposureKeyRepository.findByWildcard(wildcard);
        if (!result.isEmpty()) {
            /*List<SeriesDataEvent> data = */seriesDataRepository.findByWildcard(wildcard.toLowerCase(), context.getDate());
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
        if (!StringUtils.contains(name, TagGroupEnum.WILDCARD_TAG)) {
            return null;
        }
        // encode '%' character() for sql like criteria
        if (StringUtils.contains(name, WILDCARD_SQL)) {
            name = name.replace(WILDCARD_SQL, WILDCARD_SQL_PRESERVE);
        }
        name = name.replace(TagGroupEnum.WILDCARD_TAG, WILDCARD_SQL);
        return name;
    }

}
