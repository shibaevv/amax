package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.dao.CacheDao;
import au.com.totemsoft.amax.dao.EntityNotFoundException;
import au.com.totemsoft.amax.dao.ExposureKeyRepository;
import au.com.totemsoft.amax.dao.SeriesDataRepository;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import au.com.totemsoft.amax.tool.JsonHelper;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component("exposureKeyTranslator")
public class ExposureKeyEventTranslator extends AbstractEventTranslator<ExposureKeyEvent> {

    private final JsonHelper jsonHelper;
    private final CacheDao cacheDao;
    private final ExposureKeyRepository exposureKeyRepository;
    private final SeriesDataRepository seriesDataRepository;

    public ExposureKeyEventTranslator(
            JsonHelper jsonHelper,
            CacheDao cacheDao,
            ExposureKeyRepository exposureKeyRepository,
            SeriesDataRepository seriesDataRepository) {
        super();
        this.jsonHelper = jsonHelper;
        this.cacheDao = cacheDao;
        this.exposureKeyRepository = exposureKeyRepository;
        this.seriesDataRepository = seriesDataRepository;
    }

    @Override
    public void translateTo(ExposureKeyEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        if (data == null) {
            return;
        }
        try {
            ExposureKeyEvent source = jsonHelper.fromCharBuffer(data, ExposureKeyEvent.class);
            BeanUtils.copyProperties(source, event);
            trace(event, sequence, Optional.empty());
            Long keyId = source.getId();
            // ExposureKeyEvent not already loaded
            boolean load = source.getSeriesData() == null;
            if (load && keyId != null && keyId > 0L) {
                source = exposureKeyRepository.findById(keyId)
                    .orElseThrow(() -> new EntityNotFoundException(keyId, ExposureKeyEvent.class));
                BeanUtils.copyProperties(source, event, ExposureKeyEvent.IGNORE);
                // check for wildcard
                // TODO: improve ExposureKeyEvent.children ???
                if (event.isWildcard()) {
                    final Context context = event.getContext();
                    final Integer paramType = event.getParamType();
                    // pre-load caches
                    // TODO: RefData [] and [?], eg W2=BANK.DERIVATIVES.[MKT_REGION__DIVISION__DRVS].EQU.MARKET.WEIGHTED_MARKET.P/V.[?]
                    List<ExposureKeyEvent> eks = cacheDao.findByWildcard(event, context);
                    for (ExposureKeyEvent ek : eks) {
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
