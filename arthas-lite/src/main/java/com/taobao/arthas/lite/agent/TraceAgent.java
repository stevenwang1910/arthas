package com.taobao.arthas.lite.agent;

import java.lang.instrument.Instrumentation;
import java.lang.instrument.UnmodifiableClassException;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Trace agent implementation
 */
public class TraceAgent {
    private static final Logger logger = LoggerFactory.getLogger(TraceAgent.class);
    private static Instrumentation instrumentation;
    private static String classPattern;
    private static String methodPattern;

    public static void premain(String args, Instrumentation inst) {
        instrumentation = inst;
        logger.info("Trace agent started with args: {}", args);
        
        if (args != null && !args.isEmpty()) {
            String[] parts = args.split(" ");
            if (parts.length >= 2) {
                classPattern = parts[0];
                methodPattern = parts[1];
                logger.info("Class pattern: {}, Method pattern: {}", classPattern, methodPattern);
                
                // Create and add the transformer
                TraceTransformer transformer = new TraceTransformer();
                instrumentation.addTransformer(transformer, true);
                
                // Retransform existing classes
                for (Class<?> clazz : instrumentation.getAllLoadedClasses()) {
                    if (Pattern.matches(classPattern.replace("*", ".*"), clazz.getName())) {
                        try {
                            instrumentation.retransformClasses(clazz);
                            logger.info("Retransformed class: {}", clazz.getName());
                        } catch (UnmodifiableClassException e) {
                            logger.warn("Cannot retransform class: " + clazz.getName(), e);
                        }
                    }
                }
            }
        }
    }

    public static String getClassPattern() {
        return classPattern;
    }

    public static String getMethodPattern() {
        return methodPattern;
    }
}
