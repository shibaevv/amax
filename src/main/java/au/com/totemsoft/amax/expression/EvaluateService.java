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
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.ServiceException;
import au.com.totemsoft.amax.model.Context;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.model.RuleInputEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.model.translator.RuleEventTranslator;
import au.com.totemsoft.amax.tool.BeanUtils;
import au.com.totemsoft.amax.tool.RuleDisruptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Component
@RequiredArgsConstructor
@Log4j2
public class EvaluateService {

    private final ExpressionUtils expressionUtils;

    private final ObjectMapper objectMapper;

    private final RuleDisruptor outputRuleDisruptor;
    private final RuleEventTranslator ruleEventTranslator;

    private EvaluationContext createEvaluationContext(String expression) throws SecurityException {
        final StandardEvaluationContext context = expressionUtils.createEvaluationContext();
        //
        ExpressionUtils.registerFunction(context, TemplateContext.tmpl,  "tmpl");
        ExpressionUtils.registerFunction(context, TemplateContext.bstof, "bstof");
        ExpressionUtils.registerFunction(context, TemplateContext.wstof, "wstof");
        ExpressionUtils.registerFunction(context, TemplateContext.excl,  "excl");
        ExpressionUtils.registerFunction(context, TemplateContext.incl,  "incl");
        //
        // replace function(s) from base context
        if (StringUtils.startsWithIgnoreCase(expression, "#ITR(")) {
            ExpressionUtils.registerFunction(context, IteratorContext.itr,   "itr");
            log.info("registerFunctions: itrSum, itrMultiply");
            ExpressionUtils.registerFunction(context, IteratorContext.itrSum, "sum", "plus", "add");
            ExpressionUtils.registerFunction(context, IteratorContext.itrMultiply, "multiply", "product", "mult");
        }
        //
        return context;
    }

    public void evaluate(RuleEvent event, List<Key> eks) throws Exception {
        final Context context = event.getContext();
        final long ruleId = context.getRuleId();
        final String expression = event.getExpression();
        final EvaluationContext evaluationContext = createEvaluationContext(expression);
        log.info("evaluate rule #{} [{}] started ..", ruleId, expression);
        // ALL inputs/outputs (including generated)
        final Collection<RuleInputEvent> inputs = event.inputs(null);
        final Collection<RuleInputEvent> outputs = event.outputs(null);
        log.info("evaluation inputs: {}", inputs);
        log.info("evaluation outputs: {}", outputs);
        for (RuleInputEvent output : outputs) {
            final Long outputKeyId = output.getKeyId();
            Key outputEk = null;
            for (Iterator<Key> iter = eks.iterator(); iter.hasNext(); ) {
                Key ek = iter.next();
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
                final Long inputKeyId = input.getKeyId();
                // constant
                if (inputKeyId == null) {
                    log.info("[CONSTANT] input: {}", input);
                    //add(parameters, input);
                    iter.remove();
                    continue;
                }
                // input has marked with outputKeyId
                if (outputKeyId.equals(input.getKeyId())) {
                    Key inputEk = findMatch(eks, input);
                    if (inputEk != null) {
                        log.info("1). inputEk: {}", inputEk);
                        final SeriesDataEvent sd = inputEk.getSeriesData();
                        if (sd != null) {
                            baseCurrency = sd.getBaseCurrency();
                        }
                        add(parameters, inputEk);
                        iter.remove();
                    }
                }
                else {
                    List<Key> inputEks = findBestMatch(eks, input, outputEk);
                    if (inputEks != null) {
                        for (Key inputEk : inputEks) {
                            log.info("2). inputEk: {}", inputEk);
                            final SeriesDataEvent sd = inputEk.getSeriesData();
                            if (sd != null) {
                                baseCurrency = sd.getBaseCurrency();
                            }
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
                log.warn("evaluate rule #{} [{}] [null]", ruleId, expression);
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
            else if (values instanceof Key[]) {
                log.warn("TODO: Key[]: {}", values);
                Key[] ekValues = (Key[]) values;
                for (Key ekValue : ekValues) {
                    SeriesDataEvent sd = ekValue.getSeriesData();
                    newExposure = sd.getExposure();
                    break;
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

    private Key findMatch(List<Key> keys, RuleInputEvent input) {
        final Long inputKeyId = input.getKeyId();
        for (Iterator<Key> iter = keys.iterator(); iter.hasNext(); ) {
            Key key = iter.next();
            // TODO: isWildcard, isTemplate ???
            if (!key.isInput()) {
                log.warn("NOT AN INPUT KEY: {}", key);
                continue;
            }
            if (inputKeyId != null && inputKeyId.equals(key.getId())) {
                iter.remove();
                return key;
            }
        }
        return null;
    }

    private List<Key> findBestMatch(List<Key> keys, RuleInputEvent input, Key output) {
        log.info("findBestMatch:\n\teks={},\n\tinput={},\n\toutput={}", keys, input, output);
        final Long inputKeyId = input.getKeyId();
        // find best match input parameter(s)
        int distance = Integer.MAX_VALUE;
        final List<Key> result = new ArrayList<>();
        final LevenshteinDistance levenshtein = LevenshteinDistance.getDefaultInstance();
        for (Iterator<Key> iter = keys.iterator(); iter.hasNext(); ) {
            final Key key = iter.next();
            if (key.isWildcard()) {
                // TODO: recursive call for wildcard ???
                log.info("Wildcard: {}", key);
            }
            if (key.isTemplate()) {
                // TODO: recursive call for template ???
                log.info("Template: {}", key);
            }
            if (!key.isInput()) {
                log.warn("NOT AN INPUT KEY: {}", key);
                continue;
            }
            if (inputKeyId != null && inputKeyId.equals(key.getId())) {
                iter.remove();
                return Arrays.asList(key);
            }
            int d = levenshtein.apply(output.getAlias(), key.getAlias());
            log.info("findBestMatch.getDistance={}:\n\toutput={},\n\tek={}", d, output, key);
            if (distance < d) {
                continue; // bad match
            }
            if (distance > d) {
                // new best match
                distance = d;
                if (!result.isEmpty()) {
                    result.clear();
                }
            }
            result.add(key);
            //
            if (distance == 0) {
                break; // exact match
            }
        }
        if (CollectionUtils.isNotEmpty(result)) {
            if (distance == 0) {
                keys.removeAll(result); // exact match
            }
        }
        return result;
    }

    @SuppressWarnings("unused")
    private void add(Map<String, Object> parameters, RuleInputEvent input) {
        final String key = input.getName();
        parameters.computeIfAbsent(key, k -> input);
    }

    private void add(Map<String, Object> parameters, Key inputEk) {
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
            else if (inputEk.isTemplate()) {
                //TODO:
                parameters.put(key, inputEk); // overwrite
            }
        }
    }

}
