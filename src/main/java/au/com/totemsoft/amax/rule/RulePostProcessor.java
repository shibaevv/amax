package au.com.totemsoft.amax.rule;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.AbstractProcessor;
import au.com.totemsoft.amax.dao.SeriesDataRepository;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;

@Component
// Caused by: org.springframework.beans.factory.BeanNotOfRequiredTypeException: Bean named 'rulePostProcessor' is expected to be of type 'au.com.totemsoft.amax.rule.RulePostProcessor' but was actually of type 'com.sun.proxy.$Proxy111'
//@Transactional(propagation = Propagation.REQUIRED, readOnly = false)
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
        trace(outputSd, sequence, endOfBatch);
        outputSd = seriesDataRepository.save(outputSd);
        info(outputSd, sequence, endOfBatch);
    }

}
