package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.dao.RuleEventDao;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import au.com.totemsoft.amax.tool.JsonHelper;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component("ruleTranslator")
public class RuleEventTranslator extends AbstractEventTranslator<RuleEvent> {

    private final JsonHelper jsonHelper;
    private final RuleEventDao ruleEventDao;

    public RuleEventTranslator(
            JsonHelper jsonHelper,
            RuleEventDao ruleEventDao) {
        super();
        this.jsonHelper = jsonHelper;
        this.ruleEventDao = ruleEventDao;
    }

    @Override
    public void translateTo(RuleEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        try {
            RuleEvent source = jsonHelper.fromCharBuffer(data, RuleEvent.class);
            trace(source, sequence, Optional.empty());
            BeanUtils.copyProperties(source, event);
            final Long ruleId = source.getId();
            if (ruleId > 0L) {
                source = ruleEventDao.findById(ruleId);
                BeanUtils.copyProperties(source, event, RuleEvent.IGNORE);
            }
            debug(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

}
