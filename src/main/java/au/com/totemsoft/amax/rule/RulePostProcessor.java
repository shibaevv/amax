package au.com.totemsoft.amax.rule;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.AbstractProcessor;
import au.com.totemsoft.amax.dao.SeriesDataRepository;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;

@Component
public class RulePostProcessor extends AbstractProcessor<RuleEvent> {

    private final SeriesDataRepository seriesDataRepository;

    public RulePostProcessor(
            SeriesDataRepository seriesDataRepository) {
        super("Publisher Processor");
        this.seriesDataRepository = seriesDataRepository;
    }

    @Override
    public void onEvent(RuleEvent event, long sequence, boolean endOfBatch) throws Exception {
        SeriesDataEvent outputSd = event.getExposureKey().getSeriesData();
        if (outputSd.getId() != null) {
            warn(outputSd, sequence, endOfBatch);
        }
        outputSd = seriesDataRepository.save(outputSd);
        info(outputSd, sequence, endOfBatch);
    }

}
