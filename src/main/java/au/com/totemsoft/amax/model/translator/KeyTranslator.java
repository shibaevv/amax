package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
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

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component
@RequiredArgsConstructor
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
                    final Context context = event.getContext();
                    final Integer paramType = event.getParamType();
                    // pre-load caches
                    // TODO: RefData [] and [?], eg W2=BANK.DERIVATIVES.[MKT_REGION__DIVISION__DRVS].EQU.MARKET.WEIGHTED_MARKET.P/V.[?]
                    List<Key> eks = cacheDao.findByWildcard(event, context);
                    for (Key ek : eks) {
                        if (ek.getParamType() == null) {
                            ek.setParamType(paramType);
                        }
                        SeriesDataEvent sd = seriesDataRepository.findByKeyIdAndDate(ek.getId(), context.getDate())
                            .orElse(null);
                        ek.setSeriesData(sd);
                    }
                    event.setChildren(eks);
                }
            }
            debug(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

}
