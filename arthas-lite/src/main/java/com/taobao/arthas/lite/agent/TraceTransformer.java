package com.taobao.arthas.lite.agent;

import javassist.*;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.security.ProtectionDomain;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class transformer for method trace
 */
public class TraceTransformer implements ClassFileTransformer {
    private static final Logger logger = LoggerFactory.getLogger(TraceTransformer.class);

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                           ProtectionDomain protectionDomain, byte[] classfileBuffer)
            throws IllegalClassFormatException {

        String normalizedClassName = className.replace('/', '.');
        String classPattern = TraceAgent.getClassPattern().replace("*", ".*");

        if (!Pattern.matches(classPattern, normalizedClassName)) {
            return null;
        }

        try {
            ClassPool pool = ClassPool.getDefault();
            CtClass ctClass = pool.makeClass(new java.io.ByteArrayInputStream(classfileBuffer));

            String methodPattern = TraceAgent.getMethodPattern().replace("*", ".*");

            // Instrument all matching methods
            CtMethod[] methods = ctClass.getDeclaredMethods();
            for (CtMethod method : methods) {
                if (Pattern.matches(methodPattern, method.getName())) {
                    instrumentMethod(method);
                }
            }

            byte[] transformedClass = ctClass.toBytecode();
            ctClass.detach();
            return transformedClass;
        } catch (Exception e) {
            logger.error("Error transforming class: " + normalizedClassName, e);
            return null;
        }
    }

    private void instrumentMethod(CtMethod method) throws CannotCompileException {
        // Add method entry timestamp
        method.insertBefore("long startTime = System.nanoTime();");

        // Add method exit timestamp and print duration
        method.insertAfter("long duration = System.nanoTime() - startTime; " +
                "System.out.println(\"Method: \" + $0.getClass().getName() + \"\\.\" + $1 + \"() executed in \" + duration + \" ns\");");

        // Instrument method calls within the method
        method.instrument(new ExprEditor() {
            @Override
            public void edit(MethodCall m) throws CannotCompileException {
                m.replace("{\n" +
                        "    long callStartTime = System.nanoTime();\n" +
                        "    $_ = $proceed($$);\n" +
                        "    long callDuration = System.nanoTime() - callStartTime;\n" +
                        "    System.out.println(\"Call: \" + $0.getClass().getName() + \".\" + $1 + \"() executed in \" + callDuration + \" ns\");\n" +
                        "}");
            }
        });
    }
}
