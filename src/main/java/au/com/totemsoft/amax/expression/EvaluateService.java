package au.com.totemsoft.amax.expression;

import java.math.BigDecimal;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.TypeConverter;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.ServiceException;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.RuleInputEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.model.TagGroupEnum;
import au.com.totemsoft.amax.model.translator.RuleEventTranslator;
import au.com.totemsoft.amax.tool.BeanUtils;
import au.com.totemsoft.amax.tool.RuleDisruptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RequiredArgsConstructor
@Component
@Log4j2
public class EvaluateService {

    private final ExpressionUtils expressionUtils;

    private final ObjectMapper objectMapper;
    /** A type converter can convert values between different types encountered during expression evaluation. */
    private final TypeConverter typeConverter;

    private final RuleDisruptor outputRuleDisruptor;
    private final RuleEventTranslator ruleEventTranslator;

    private EvaluationContext getEvaluationContext(String expression) throws SecurityException {
        StandardEvaluationContext context = expressionUtils.getEvaluationContext();
        //
        context.setTypeConverter(typeConverter);
        //
        expressionUtils.registerFunction(context, TemplateContext.tmpl,  "tmpl");
        expressionUtils.registerFunction(context, TemplateContext.bstof, "bstof");
        expressionUtils.registerFunction(context, TemplateContext.wstof, "wstof");
        expressionUtils.registerFunction(context, TemplateContext.excl,  "excl");
        expressionUtils.registerFunction(context, TemplateContext.incl,  "incl");
        //
        expressionUtils.registerFunction(context, TemplateContext.itr,   "itr");
        // replace function(s) from base context
        boolean itr = StringUtils.startsWithIgnoreCase(expression, "#ITR(");
        expressionUtils.registerFunction(context, itr ? TemplateContext.itrSum : ExpressionUtils.sum, "sum");
        expressionUtils.registerFunction(context, itr ? TemplateContext.itrMultiply : ExpressionUtils.multiply, "multiply", "product", "mult");
        //
        return context;
    }

    public void evaluate(RuleEvent event, List<ExposureKeyEvent> eks) throws Exception {
        final Context context = event.getContext();
        final long ruleId = context.getRuleId();
        final String expression = event.getExpression();
        final EvaluationContext evaluationContext = getEvaluationContext(expression);
        log.info("evaluate rule #{} [{}] started ..", ruleId, expression);
        //
        final Collection<RuleInputEvent> inputs = event.inputs(false);
        final Collection<RuleInputEvent> outputs = event.outputs(false);
        log.info("evaluation inputs: {}", inputs);
        log.info("evaluation outputs: {}", outputs);
        for (RuleInputEvent output : outputs) {
            final Long outputKeyId = output.getKeyId();
            ExposureKeyEvent outputEk = null;
            for (Iterator<ExposureKeyEvent> iter = eks.iterator(); iter.hasNext(); ) {
                ExposureKeyEvent ek = iter.next();
                if (outputKeyId.equals(ek.getId())) {
                    iter.remove();
                    outputEk = ek;
                    break;
                }
            }
            if (outputEk == null) {
                throw new ServiceException("FIXME: No output exposure key found for " + output);
            }
            SeriesDataEvent outputSd = outputEk.getSeriesData();
            if (outputSd == null) {
                log.debug("No data found for {}, creating new one ..", outputEk);
                outputSd = SeriesDataEvent.builder()
                    .keyId(outputKeyId)
                    .date(outputEk.getContext().getDate())
                    .currency(outputEk.getCurrency())
                    .context(context)
                    .build();
                outputEk.setSeriesData(outputSd);
            }
            final Map<String, Object> parameters = new LinkedHashMap<>();
            // find matching input(s)
            String baseCurrency = outputEk.getCurrency();
            for (Iterator<RuleInputEvent> iter = inputs.iterator(); iter.hasNext(); ) {
                final RuleInputEvent input = iter.next();
                final Long inputExposureKeyId = input.getKeyId();
                // constant
                if (inputExposureKeyId == null) {
                    log.info("[CONSTANT] input: {}", input);
                    //add(parameters, input);
                    iter.remove();
                    continue;
                }
                // input has marked with outputKeyId
                if (outputKeyId.equals(input.getKeyId())) {
                    ExposureKeyEvent inputEk = findMatch(eks, input);
                    if (inputEk != null) {
                        //log.info("1). inputEk: {}", inputEk);
                        baseCurrency = inputEk.getSeriesData().getBaseCurrency();
                        add(parameters, inputEk);
                        iter.remove();
                    }
                }
                else {
                    List<ExposureKeyEvent> inputEks = findBestMatch(eks, input, outputEk);
                    if (inputEks != null) {
                        for (ExposureKeyEvent inputEk : inputEks) {
                            log.info("2). inputEk: {}", inputEk);
                            baseCurrency = inputEk.getSeriesData().getBaseCurrency();
                            add(parameters, inputEk);
                        }
                    }
                }
            }
            outputSd.setBaseCurrency(baseCurrency);
            //
            log.info("evaluation parameters: {}", parameters);
            final Object values = expressionUtils.evaluate(evaluationContext, expression, parameters, Object.class);
            BigDecimal newExposure = null;
            if (values == null) {
                log.warn("Evaluation return: [null]");
            }
            else if (values instanceof BigDecimal) {
                newExposure = (BigDecimal) values;
                log.info("evaluate rule #{} [{}] return: {}", ruleId, expression, newExposure);
            }
            else if (values instanceof SeriesDataEvent) {
                log.warn("TODO: SeriesDataEvent: {}", values);
                SeriesDataEvent sd = (SeriesDataEvent) values;
                if (outputKeyId == sd.getKeyId()) {
                    newExposure = sd.getExposure();
                    break;
                }
            }
            else if (values instanceof ExposureKeyEvent[]) {
                log.warn("TODO: ExposureKeyEvent[]: {}", values);
                ExposureKeyEvent[] ekValues = (ExposureKeyEvent[]) values;
                for (ExposureKeyEvent ekValue : ekValues) {
                    SeriesDataEvent sd = ekValue.getSeriesData();
                    newExposure = sd.getExposure();
                    break; // TODO:
                }
            }
            else {
                throw new ServiceException("Unhandled values class: " + Arrays.asList(values));
            }
            //
            BigDecimal oldExposure = outputSd.getExposure();
            if (oldExposure != null && BeanUtils.compareTo(oldExposure, newExposure) != 0) {
                log.error(outputEk + ": " + oldExposure + " != " + newExposure);
            }
            else {
                outputSd.setExposure(newExposure);
            }
            //
            // publishing rule result(s) via the Event Publisher
            log.debug("publishing rule #{} result ..", ruleId, outputSd);
            String s = objectMapper.writeValueAsString(event);
            outputRuleDisruptor.getRingBuffer().publishEvent(ruleEventTranslator,
                CharBuffer.allocate(s.length()).put(s)
            );
        }
        log.info("evaluate rule #{} [{}] completed.", ruleId, expression);
    }

    private ExposureKeyEvent findMatch(List<ExposureKeyEvent> eks, RuleInputEvent input) {
        final Long inputExposureKeyId = input.getKeyId();
        for (Iterator<ExposureKeyEvent> iter = eks.iterator(); iter.hasNext(); ) {
            ExposureKeyEvent inputEk = iter.next();
            // TODO: isWildcard, isTemplate ???
            if (!inputEk.isInput()) {
                continue;
            }
            if (inputExposureKeyId != null && inputExposureKeyId.equals(inputEk.getId())) {
                iter.remove();
                return inputEk;
            }
        }
        return null;
    }

    private List<ExposureKeyEvent> findBestMatch(List<ExposureKeyEvent> eks, RuleInputEvent input, ExposureKeyEvent output) {
        log.info("findBestMatch:\n\teks={},\n\tinput={},\n\toutput={}", eks, input, output);
        final Long inputKeyId = input.getKeyId();
        // find best match input parameter(s)
        int distance = Integer.MAX_VALUE;
        List<ExposureKeyEvent> result = null;
        for (Iterator<ExposureKeyEvent> iter = eks.iterator(); iter.hasNext(); ) {
            ExposureKeyEvent ek = iter.next();
            if (ek.isWildcard()) {
                // recursive call for wildcard ???
            }
            if (ek.isTemplate()) {
                // TODO: ???
                continue;
            }
            if (!ek.isInput()) {
                continue;
            }
            if (inputKeyId != null && inputKeyId.equals(ek.getId())) {
                iter.remove();
                return Arrays.asList(ek);
            }
            //int d = StringUtils.getLevenshteinDistance(output.getName(), ek.getName());
            int d = getDistance(output, ek);
            if (distance < d) {
                continue; // bad match
            }
            if (result == null) {
                result = new ArrayList<>();
            }
            if (distance > d) {
                // new best match
                distance = d;
                if (!result.isEmpty()) {
                    result.clear();
                }
            }
            result.add(ek);
            //
            if (distance == 0) {
                break; // exact match
            }
        }
        if (CollectionUtils.isNotEmpty(result)) {
            if (distance == 0) {
                eks.removeAll(result); // exact match
            }
            return result;
        }
        return null;
    }

    /**
     * <p>Find the distance between two Strings.</p>
     * @param ek1  the first String, must not be null
     * @param ek2  the second String, must not be null
     * @return result distance
     */
    private int getDistance(ExposureKeyEvent ek1, ExposureKeyEvent ek2) {
        String[] ekTags1 = ek1.tagNames();
        String[] ekTags2 = ek2.tagNames();
        TagGroupEnum[] values = TagGroupEnum.values();
        int d = values.length - 1;
        for (TagGroupEnum value : values) {
            int idx = value.getId() - 1; // 1 based
            if (idx < 0) {
                continue;
            }
            String t1 = ekTags1[idx];
            String t2 = ekTags2[idx];
            if (t1.equals(t2) || TagGroupEnum.WILDCARD_TAG.equals(t1) || TagGroupEnum.WILDCARD_TAG.equals(t2)) {
                d--;
            }
        }
        return d;
    }

    @SuppressWarnings("unused")
    private void add(Map<String, Object> parameters, RuleInputEvent input) {
        final String key = input.getName();
        parameters.computeIfAbsent(key, k -> input);
    }

    private void add(Map<String, Object> parameters, ExposureKeyEvent inputEk) {
        final String key = inputEk.getName();
        //SeriesDataEvent inputSd = inputEk.getSeriesData();
        if (key != null) {
            //parameters.compute(key, (k, v) -> inputEk);
            if (!parameters.containsKey(key)) {
                parameters.put(key, inputEk);
            }
            else if (inputEk.isWildcard()) {
                parameters.put(key, inputEk); // overwrite
            }
        }
    }

}
