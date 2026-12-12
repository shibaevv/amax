package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.dao.CacheDao;
import au.com.totemsoft.amax.dao.EntityNotFoundException;
import au.com.totemsoft.amax.dao.KeyRepository;
import au.com.totemsoft.amax.dao.SeriesDataRepository;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import au.com.totemsoft.amax.tool.JsonHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component
@RequiredArgsConstructor
@Log4j2
public class KeyTranslator extends AbstractEventTranslator<Key> {

    private final JsonHelper jsonHelper;
    private final CacheDao cacheDao;
    private final KeyRepository keyRepository;
    private final SeriesDataRepository seriesDataRepository;

    @Override
    public void translateTo(Key event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        if (data == null) {
            return;
        }
        try {
            Key source = jsonHelper.fromCharBuffer(data, Key.class);
            BeanUtils.copyProperties(source, event);
            trace(event, sequence, Optional.empty());
            Long keyId = source.getId();
            // Key not already loaded
            boolean load = source.getSeriesData() == null;
            if (load && keyId != null && keyId > 0L) {
                source = keyRepository.findById(keyId)
                    .orElseThrow(() -> new EntityNotFoundException(keyId, Key.class));
                BeanUtils.copyProperties(source, event, Key.IGNORE);
                // check for wildcard
                // TODO: improve Key.children ???
                if (event.isWildcard()) {
                    setChildren(event);
                }
                else if (event.isTemplate()) {
                    // TODO: implement
                    setChildren(event);
                }
            }
            info(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    private void setChildren(Key event) {
        //info(event, sequence, Optional.empty());
        final Context context = event.getContext();
        final Date date = context.getDate();
        final Integer paramType = event.getParamType();
        // pre-load caches
        // TODO: RefData [] and [?], eg W2=BANK.DERIVATIVES.[MKT_REGION__DIVISION__DRVS].EQU.MARKET.WEIGHTED_MARKET.P/V.[?]
        final List<Key> keys = cacheDao.findByWildcard(event, context);
        //log.info("cacheDao.findByWildcard({}) -> keys: {}", event, keys);
        for (Key key : keys) {
            if (key.getParamType() == null) {
                key.setParamType(paramType);
            }
            final SeriesDataEvent sd = seriesDataRepository.findByKeyIdAndDate(key.getId(), date)
                .orElse(null);
            //log.info("findByKeyIdAndDate({}, {}) -> {}", key.getId(), date, sd);
            key.setSeriesData(sd);
        }
        event.setChildren(keys);
    }
}
