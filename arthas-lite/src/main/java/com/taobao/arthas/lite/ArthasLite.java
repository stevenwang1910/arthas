package com.taobao.arthas.lite;

import com.taobao.arthas.core.advisor.Advice;
import com.taobao.arthas.core.advisor.AdviceListener;
import com.taobao.arthas.core.advisor.Enhancer;
import com.taobao.arthas.core.util.matcher.GroupMatcher;
import com.taobao.arthas.core.util.matcher.Matcher;
import com.taobao.arthas.core.util.matcher.WildcardMatcher;
import com.taobao.middleware.cli.CLI;
import com.taobao.middleware.cli.CommandLine;
import com.taobao.middleware.cli.annotations.CLIConfigurator;
import com.taobao.middleware.cli.annotations.Name;
import com.taobao.middleware.cli.annotations.Summary;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Scanner;
import java.lang.instrument.Instrumentation;
import java.lang.management.ManagementFactory;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Scanner;
import java.util.jar.JarFile;
import com.sun.tools.attach.VirtualMachine;
import java.security.CodeSource;
import java.util.jar.JarFile;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;
import java.util.ArrayList;

/**
 * Arthas Lite 主类
 * @author lyxs
 */
@Name("arthas-lite")
@Summary("Arthas Lite - 轻量级 Java 诊断工具")
public class ArthasLite {
    private static final String ARTHAS_CORE_JAR = "arthas-core.jar";
    private static final String ARTHAS_AGENT_JAR = "arthas-agent-jar-with-dependencies.jar";
    private static String targetPid = null;

    public static void main(String[] args) throws Exception {
        // 解析命令行参数
        List<String> commandArgs = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            if ("--pid".equals(args[i]) && i + 1 < args.length) {
                targetPid = args[i + 1];
                i++;
            } else {
                commandArgs.add(args[i]);
            }
        }

        // 初始化SpyAPI
        initSpy();
        
        // 检查是否有命令行参数
        if (!commandArgs.isEmpty()) {
            // 直接执行命令
            executeCommand(commandArgs.toArray(new String[0]));
            return;
        }
        
        // 进入交互模式
        runInteractiveMode();
    }
    
    private static void initSpy() throws Exception {
        try {
            // Try to load SpyAPI from BootstrapClassLoader
            Class.forName("com.taobao.arthas.spy.SpyAPI", true, null);
        } catch (ClassNotFoundException e) {
            // If not found, try to find arthas-agent-jar-with-dependencies.jar in agent module target directory
            File agentJar = new File("../../agent/target/" + ARTHAS_AGENT_JAR);
            if (!agentJar.exists()) {
                throw new IllegalStateException("can not find " + ARTHAS_AGENT_JAR + " in " + agentJar.getAbsolutePath());
            }
            // Attach to target process if pid is provided
            if (targetPid != null) {
                VirtualMachine vm = VirtualMachine.attach(targetPid);
                try {
                    vm.loadAgent(agentJar.getAbsolutePath());
                } finally {
                    vm.detach();
                }
            } else {
                // Use javaagent to load agent jar
                String agentArgs = null;
                Instrumentation instrumentation = null;
                try {
                    // Use reflection to get Instrumentation instance
                    Method getInstrumentation = ClassLoader.getSystemClassLoader().loadClass("sun.instrument.InstrumentationImpl").getMethod("getInstrumentation");
                    instrumentation = (Instrumentation) getInstrumentation.invoke(null);
                } catch (Exception ex) {
                    // ignore
                }
                if (instrumentation == null) {
                    throw new IllegalStateException("can not get Instrumentation instance");
                }
                instrumentation.appendToBootstrapClassLoaderSearch(new JarFile(agentJar));
            }
        }
    }
    
    private static void executeCommand(String[] args) throws Exception {
        if (args.length < 1) {
            System.err.println("Usage: arthas-lite <command> [options]");
            return;
        }
        
        String command = args[0];
        String[] commandArgs = java.util.Arrays.copyOfRange(args, 1, args.length);
        
        switch (command) {
            case "thread":
                ThreadCommand threadCommand = new ThreadCommand();
                CLI cli = CLIConfigurator.define(ThreadCommand.class, true);
                CommandLine commandLine = cli.parse(java.util.Arrays.asList(commandArgs));
                CLIConfigurator.inject(commandLine, threadCommand);
                threadCommand.execute();
                break;
            case "trace":
                TraceCommand traceCommand = new TraceCommand();
                CLI traceCli = CLIConfigurator.define(TraceCommand.class, true);
                CommandLine traceCommandLine = traceCli.parse(java.util.Arrays.asList(commandArgs));
                CLIConfigurator.inject(traceCommandLine, traceCommand);
                traceCommand.execute();
                break;
            default:
                System.err.println("Unknown command: " + command);
                break;
        }
    }
    
    private static void runInteractiveMode() throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Arthas Lite 交互模式");
        System.out.println("输入 'help' 查看帮助，'exit' 退出");
        
        while (true) {
            System.out.print("arthas-lite> ");
            String line = scanner.nextLine().trim();
            
            if (line.isEmpty()) {
                continue;
            }
            
            if ("exit".equals(line) || "quit".equals(line)) {
                break;
            }
            
            if ("help".equals(line)) {
                printHelp();
                continue;
            }
            
            // 解析并执行命令
                try {
                    String[] args = line.split(" ");
                    executeCommand(args);
                } catch (Exception e) {
                    System.err.println("Error executing command: " + e.getMessage());
                }
        }
        
        scanner.close();
        System.out.println("Exiting Arthas Lite");
    }
    
    private static void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  thread - Display thread information");
        System.out.println("  trace <class-pattern> <method-pattern> - Trace method execution time");
        System.out.println("  exit/quit - Exit interactive mode");
    }
}