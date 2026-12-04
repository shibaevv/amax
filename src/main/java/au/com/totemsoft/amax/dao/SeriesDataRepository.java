package au.com.totemsoft.amax.dao;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import au.com.totemsoft.amax.dao.cache.NamedCache;
import au.com.totemsoft.amax.dao.cache.NamedCache.SeriesDataEventCache;
import au.com.totemsoft.amax.model.SeriesDataEvent;

@Repository
public interface SeriesDataRepository extends JpaRepository<SeriesDataEvent, Long> {

    /** findByKeyIdAndDate */
    @Cacheable(value = SeriesDataEventCache.findByKeyIdAndDate, key = "#keyId", unless = NamedCache.resultIsNull)
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    Optional<SeriesDataEvent> findByKeyIdAndDate(long keyId, Date date);

    @Cacheable(value = SeriesDataEventCache.findByRuleId, key = "#ruleId")
    @Query("SELECT sd FROM SeriesDataEvent sd, RuleInputEvent ri WHERE ri.ruleId = :ruleId AND sd.date = :date AND sd.keyId = ri.keyId")
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    List<SeriesDataEvent> findByRuleId(@Param("ruleId") long ruleId, @Param("date") Date date);

    @Cacheable(value = SeriesDataEventCache.findByWildcard, key = "#wildcard")
    @Query("SELECT sd FROM SeriesDataEvent sd, ExposureKeyEvent ek WHERE LOWER(ek.name) LIKE :wildcard AND ek.type IN ('R', 'A') AND sd.date = :date AND sd.keyId = ek.id")
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    List<SeriesDataEvent> findByWildcard(@Param("wildcard") String wildcard, @Param("date") Date date);

}
