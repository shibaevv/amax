package au.com.totemsoft.amax.dao.cache;

/**
 * Cache key/name used
 */
public interface NamedCache {

    String resultIsNull        = "#result == null";
    String resultIsEmpty       = "#result.isEmpty()";

    public interface ExposureKeyEventCache {
        // cache name(s)
        String findById        = "ExposureKeyEvent";
        String findByRuleId    = findById + ".findByRuleId";
        String findByWildcard  = findById + ".findByWildcard";
    }

    public interface RuleEventCache {
        // cache name(s)
        String findById        = "RuleEvent";
    }

    public interface SeriesDataEventCache {
        // cache key(s)
        String naturalIdGenerator   = "T(au.com.totemsoft.amax.dao.cache.SeriesDataEventGenerator).generate(#keyId, #date)";
        // cache name(s)
        String findById           = "SeriesDataEvent";
        String findByKeyIdAndDate = findById + ".findByKeyIdAndDate";
        String findByRuleId       = findById + ".findByRuleId";
        String findByWildcard     = findById + ".findByWildcard";
    }

}
