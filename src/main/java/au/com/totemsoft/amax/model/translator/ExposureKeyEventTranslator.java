package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.dao.CacheDao;
import au.com.totemsoft.amax.dao.ExposureKeyEventDao;
import au.com.totemsoft.amax.dao.SeriesDataEventDao;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import lombok.RequiredArgsConstructor;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component("exposureKeyTranslator")
@RequiredArgsConstructor
public class ExposureKeyEventTranslator extends AbstractEventTranslator<ExposureKeyEvent> {

    private final ObjectMapper objectMapper;
    private final CacheDao cacheDao;
    private final ExposureKeyEventDao exposureKeyEventDao;
    private final SeriesDataEventDao seriesDataEventDao;

    @Override
    public void translateTo(ExposureKeyEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        if (data == null) {
            return;
        }
        try {
            ExposureKeyEvent source = objectMapper.readValue(new String(data.array()), ExposureKeyEvent.class);
            BeanUtils.copyProperties(source, event);
            trace(event, sequence, Optional.empty());
            Long keyId = source.getId();
            // ExposureKeyEvent not already loaded
            boolean load = source.getSeriesData() == null;
            if (load && keyId != null && keyId > 0L) {
                source = exposureKeyEventDao.findById(keyId);
                BeanUtils.copyProperties(source, event, ExposureKeyEvent.IGNORE);
                // check for wildcard
                // TODO: improve ExposureKeyEvent.children ???
                if (event.isWildcard()) {
                    final Context context = event.getContext();
                    final Integer inputType = event.getInputType();
                    // pre-load caches
                    // TODO: RefData [] and [?], eg W2=BANK.DERIVATIVES.[MKT_REGION__DIVISION__DRVS].EQU.MARKET.WEIGHTED_MARKET.P/V.[?]
                    List<ExposureKeyEvent> eks = cacheDao.findByWildcard(event, context);
                    for (ExposureKeyEvent ek : eks) {
                        if (ek.getInputType() == null) {
                            ek.setInputType(inputType);
                        }
                        SeriesDataEvent sd = seriesDataEventDao.findByNaturalId(ek.getId(), context.getDate());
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
