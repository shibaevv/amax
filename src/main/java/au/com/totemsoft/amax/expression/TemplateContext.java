package au.com.totemsoft.amax.expression;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.Key.KeyComparator;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class TemplateContext {

    /**
     * registering user defined functions
     */
    static final Method
        tmpl,
        bstof, wstof,
        incl, excl
        ;
    static {
        try {
            tmpl        = TemplateContext.class.getDeclaredMethod("tmpl",        Key[].class);
            //
            bstof       = TemplateContext.class.getDeclaredMethod("bstof",       Integer.class, Key[].class);
            wstof       = TemplateContext.class.getDeclaredMethod("wstof",       Integer.class, Key[].class);
            //
            incl        = TemplateContext.class.getDeclaredMethod("incl",        Key[].class);
            excl        = TemplateContext.class.getDeclaredMethod("excl",        Key[].class);
        }
        catch (NoSuchMethodException e) {
            throw new SecurityException(e.getMessage(), e);
        }
    }

    /**
     * #MULT( #TMPL( #T1 ), 0.5 )
     * @param arguments - eg {Key, Key[], Key}
     * @return
     */
    public static Key[] tmpl(final Key... arguments) {
        Key[] result = incl(arguments);
        return result;
    }

    /**
     * #BSTOF( 5, #INCL( #W1, #EXCL( #W2, #W3 ), #W4 ) )
     * @param arguments - eg {Key, Key[], Key}
     * @return
     */
    public static Key[] bstof(Integer order, final Key... arguments) {
        Key[] result = incl(arguments);
        Arrays.sort(result, KeyComparator.getInstanceReverse());
        return ArrayUtils.subarray(result, 0, order);
    }

    /**
     * #WSTOF( 5, #INCL( #W1, #EXCL( #W2, #W3 ), #W4 ) )
     * @param arguments - eg {Key, Key[], Key}
     * @return
     */
    public static Key[] wstof(Integer order, final Key... arguments) {
        Key[] result = incl(arguments);
        Arrays.sort(result, KeyComparator.getInstance());
        return ArrayUtils.subarray(result, 0, order);
    }

    /**
     * #INCL( #W1, #EXCL( #W2, #W3 ), #W4 )
     * @param arguments - eg {Key, Key[], Key}
     * @return
     */
    public static Key[] incl(final Key... arguments) {
        List<Key> result = new ArrayList<>();
        incl(result, arguments);
        log.info("incl({}):\n\t{}", arguments, result);
        return result.toArray(new Key[0]);
    }
    static void incl(List<Key> result, final Object... arguments) {
        log.info("incl::arguments={}", arguments);
        for (Object argument : arguments) {
            if (argument == null) {
                continue;
            }
            if (argument instanceof Key) {
                inclKeyEvent(result, (Key) argument);
            }
            else if (argument instanceof Key[])  {
                inclKeyEvent(result, (Key[]) argument);
            }
            else {
                // TODO:
            }
        }
    }
    private static void inclKeyEvent(List<Key> result, final Key... arguments) {
        for (Key argument : arguments) {
            log.info("inclKeyEvent: {}", argument);
            if (argument == null) {
                continue;
            }
            if (argument.isWildcard() || argument.isTemplate()) {
                List<Key> children = argument.getChildren();
                if (CollectionUtils.isNotEmpty(children)) {
                    for (Iterator<Key> iter = children.iterator(); iter.hasNext(); ) {
                        Key child = iter.next();
                        if (child != null && !child.isExclude()) {
                            if (!result.contains(child)) {
                                result.add(child);
                                iter.remove();
                            }
                        }
                    }
                }
            }
            if (!argument.isExclude()) {
                if (!result.contains(argument)) {
                    result.add(argument);
                }
            }
        }
    }

    /**
     * #EXCL( #W1, #INCL( #W2, #W3 ), #W4 )
     * @param arguments - eg {Key, Key[], Key}
     * @return
     */
    public static Key[] excl(final Key... arguments) {
        List<Key> result = new ArrayList<>();
        excl(result, arguments);
        return result.toArray(new Key[0]);
    }
    private static void excl(List<Key> result, final Key... arguments) {
        for (Object argument : arguments) {
            if (argument == null) {
                continue;
            }
            if (argument instanceof Key) {
                exclKeyEvent(result, (Key) argument);
            }
            else if (argument instanceof Key[])  {
                exclKeyEvent(result, (Key[]) argument);
            }
            else {
                // TODO:
            }
        }
    }
    private static void exclKeyEvent(List<Key> result, final Key... arguments) {
        for (Key argument : arguments) {
            if (argument == null) {
                continue;
            }
            if (argument.isWildcard() || argument.isTemplate()) {
                List<Key> children = argument.getChildren();
                if (CollectionUtils.isNotEmpty(children)) {
                    for (Iterator<Key> iter = children.iterator(); iter.hasNext(); ) {
                        Key child = iter.next();
                        if (child != null && !result.contains(child)) {
                            child.setExclude(true);
                            result.add(child);
                            iter.remove();
                        }
                    }
                }
            }
            if (!result.contains(argument)) {
                argument.setExclude(true);
                result.add(argument);
            }
        }
    }

}
