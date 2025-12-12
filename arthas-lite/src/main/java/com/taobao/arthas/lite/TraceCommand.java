package com.taobao.arthas.lite;

import com.taobao.arthas.core.advisor.Advice;
import com.taobao.arthas.core.advisor.AdviceListener;
import com.taobao.arthas.core.advisor.Enhancer;
import com.taobao.arthas.core.util.matcher.GroupMatcher;
import com.taobao.arthas.core.util.matcher.Matcher;
import com.taobao.arthas.core.util.matcher.WildcardMatcher;
import com.taobao.middleware.cli.annotations.Argument;
import com.taobao.middleware.cli.annotations.Description;
import com.taobao.middleware.cli.annotations.Name;
import com.taobao.middleware.cli.annotations.Option;
import com.taobao.middleware.cli.annotations.Summary;

import java.lang.instrument.Instrumentation;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Trace 命令实现
 * @author lyxs
 */
@Name("trace")
@Summary("Trace the execution time of specified method invocation")
@Description("Trace the execution time of specified method invocation\n" +
        "Example:\n" +
        "  trace org.apache.commons.lang.StringUtils isBlank\n" +
        "  trace *StringUtils isBlank")
public class TraceCommand {
    private String classPattern;
    private String methodPattern;
    private int numberOfLimit = 10;
    
    private final AtomicInteger count = new AtomicInteger(0);
    
    @Argument(argName = "class-pattern", index = 0, required = true)
    @Description("Class name pattern, use either '.' or '/' as separator")
    public void setClassPattern(String classPattern) {
        this.classPattern = classPattern;
    }
    
    @Argument(argName = "method-pattern", index = 1, required = true)
    @Description("Method name pattern")
    public void setMethodPattern(String methodPattern) {
        this.methodPattern = methodPattern;
    }
    
    @Option(shortName = "n", longName = "limits")
    @Description("Threshold of execution times")
    public void setNumberOfLimit(int numberOfLimit) {
        this.numberOfLimit = numberOfLimit;
    }
    
    public void execute() throws Exception {
        // 创建类匹配器
        Matcher<String> classMatcher = new WildcardMatcher(classPattern);
        Matcher<String> methodMatcher = new WildcardMatcher(methodPattern);
        
        // 创建增强器
        Enhancer enhancer = new Enhancer(new TraceAdviceListener(1L), true, false, classMatcher, null, methodMatcher, false);
        
        // 增强目标类
        // 需要获取 Instrumentation 实例，这里假设已经通过 agent 加载获取到
        // 由于 Arthas Lite 是独立运行的，这里简化处理
        System.out.println("Trace functionality requires Arthas agent to be loaded.");
        System.out.println("Please start your application with -javaagent:arthas-agent.jar");
        return;
    }
    
    private class TraceAdviceListener implements AdviceListener {
        private long startTime;
        private long id;
        
        public TraceAdviceListener(long id) {
            this.id = id;
        }
        
        @Override
        public long id() {
            return id;
        }
        
        @Override
        public void create() {
            // do nothing
        }
        
        @Override
        public void destroy() {
            // do nothing
        }
        
        @Override
        public void before(Class<?> clazz, String methodName, String methodDesc, Object target, Object[] args) throws Throwable {
            startTime = System.currentTimeMillis();
            System.out.println("Trace before: " + clazz.getName() + "." + methodName + methodDesc);
            if (args != null && args.length > 0) {
                System.out.println("Arguments: " + Arrays.toString(args));
            }
        }
        
        @Override
        public void afterReturning(Class<?> clazz, String methodName, String methodDesc, Object target, Object[] args, Object returnObject) throws Throwable {
            long cost = System.currentTimeMillis() - startTime;
            System.out.println("Trace afterReturning: " + clazz.getName() + "." + methodName + methodDesc + " cost " + cost + "ms");
            System.out.println("Return value: " + returnObject);
        }
        
        @Override
        public void afterThrowing(Class<?> clazz, String methodName, String methodDesc, Object target, Object[] args, Throwable throwable) throws Throwable {
            long cost = System.currentTimeMillis() - startTime;
            System.out.println("Trace afterThrowing: " + clazz.getName() + "." + methodName + methodDesc + " cost " + cost + "ms");
            System.out.println("Exception: " + throwable.getMessage());
        }
    }
}