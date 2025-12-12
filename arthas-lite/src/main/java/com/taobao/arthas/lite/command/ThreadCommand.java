package com.taobao.arthas.lite.command;

import org.apache.commons.cli.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

/**
 * Thread command implementation
 */
public class ThreadCommand {
    private static final Logger logger = LoggerFactory.getLogger(ThreadCommand.class);

    public void execute(String[] args) throws ParseException {
        Options options = new Options();
        options.addOption("h", "help", false, "Print help information");

        CommandLineParser parser = new DefaultParser();
        CommandLine cmd = parser.parse(options, args);

        if (cmd.hasOption("h")) {
            printHelp();
            return;
        }

        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();

        if (cmd.getArgs().length > 0) {
            // Print stack for specific thread
            try {
                long threadId = Long.parseLong(cmd.getArgs()[0]);
                ThreadInfo threadInfo = threadMXBean.getThreadInfo(threadId, Integer.MAX_VALUE);
                if (threadInfo != null) {
                    printThreadInfo(threadInfo);
                } else {
                    System.err.println("Thread not found: " + threadId);
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid thread ID: " + cmd.getArgs()[0]);
            }
        } else {
            // Print all threads
            ThreadInfo[] threadInfos = threadMXBean.dumpAllThreads(true, true);
            for (ThreadInfo threadInfo : threadInfos) {
                printThreadInfo(threadInfo);
            }
        }
    }

    private void printThreadInfo(ThreadInfo threadInfo) {
        System.out.println("\"" + threadInfo.getThreadName() + "\" Id=" + threadInfo.getThreadId() + " " + threadInfo.getThreadState());

        StackTraceElement[] stackTrace = threadInfo.getStackTrace();
        for (StackTraceElement stackTraceElement : stackTrace) {
            System.out.println("    at " + stackTraceElement.getClassName() + "." + stackTraceElement.getMethodName() +
                    "(" + stackTraceElement.getFileName() + ":" + stackTraceElement.getLineNumber() + ")");
        }
        System.out.println();
    }

    private void printHelp() {
        System.out.println("Usage: thread [options] [<threadId>]");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  -h, --help: Print help information");
        System.out.println("  <threadId>: Optional thread ID to print stack for");
    }
}
