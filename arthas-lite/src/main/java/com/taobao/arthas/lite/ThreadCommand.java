package com.taobao.arthas.lite;

import com.taobao.middleware.cli.annotations.Argument;
import com.taobao.middleware.cli.annotations.Description;
import com.taobao.middleware.cli.annotations.Name;
import com.taobao.middleware.cli.annotations.Option;
import com.taobao.middleware.cli.annotations.Summary;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.List;

/**
 * Thread 命令实现
 * @author lyxs
 */
@Name("thread")
@Summary("Display thread info, thread stack")
@Description("Display thread info, thread stack\n" +
        "Example:\n" +
        "  thread\n" +
        "  thread 51")
public class ThreadCommand {
    private static final ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
    
    private long id = -1;
    
    @Argument(argName = "id", index = 0, required = false)
    @Description("Thread ID")
    public void setId(long id) {
        this.id = id;
    }
    
    public void execute() {
        if (id > 0) {
            processThread();
        } else {
            processAllThreads();
        }
    }
    
    private void processThread() {
        ThreadInfo[] threadInfos = threadMXBean.getThreadInfo(new long[]{id});
        if (threadInfos == null || threadInfos.length < 1 || threadInfos[0] == null) {
            System.err.println("Thread not found: " + id);
            return;
        }
        
        ThreadInfo threadInfo = threadInfos[0];
        printThreadInfo(threadInfo);
        printStackTrace(threadInfo);
    }
    
    private void processAllThreads() {
        long[] threadIds = threadMXBean.getAllThreadIds();
        ThreadInfo[] threadInfos = threadMXBean.getThreadInfo(threadIds);
        
        List<ThreadInfo> activeThreads = new ArrayList<>();
        for (ThreadInfo threadInfo : threadInfos) {
            if (threadInfo != null) {
                activeThreads.add(threadInfo);
            }
        }
        
        System.out.println("Total active threads: " + activeThreads.size());
        System.out.println("ID\tName\t\t\t\t\tState\tPriority\tDaemon");
        System.out.println("--------------------------------------------------------------------------------");
        
        for (ThreadInfo threadInfo : activeThreads) {
            System.out.printf("%d\t%-25s\t%s\t%d\t\t%b\n",
                    threadInfo.getThreadId(),
                    threadInfo.getThreadName(),
                    threadInfo.getThreadState(),
                    threadInfo.getPriority(),
                    threadInfo.isDaemon());
        }
        
        System.out.println("\nUse 'thread <id>' to see detailed stack trace");
    }
    
    private void printThreadInfo(ThreadInfo threadInfo) {
        System.out.println("Thread Info:");
        System.out.println("ID: " + threadInfo.getThreadId());
        System.out.println("Name: " + threadInfo.getThreadName());
        System.out.println("State: " + threadInfo.getThreadState());
        System.out.println("Priority: " + threadInfo.getPriority());
        System.out.println("Daemon: " + threadInfo.isDaemon());
        System.out.println("Blocked Time: " + threadInfo.getBlockedTime() + "ms");
        System.out.println("Waited Time: " + threadInfo.getWaitedTime() + "ms");
        System.out.println("Lock Name: " + (threadInfo.getLockName() != null ? threadInfo.getLockName() : "None"));
        System.out.println("Lock Owner ID: " + (threadInfo.getLockOwnerId() != -1 ? threadInfo.getLockOwnerId() : "None"));
        System.out.println("Lock Owner Name: " + (threadInfo.getLockOwnerName() != null ? threadInfo.getLockOwnerName() : "None"));
        System.out.println();
    }
    
    private void printStackTrace(ThreadInfo threadInfo) {
        System.out.println("Stack Trace:");
        StackTraceElement[] stackTrace = threadInfo.getStackTrace();
        for (StackTraceElement element : stackTrace) {
            System.out.println("  at " + element.getClassName() + "." + element.getMethodName() + 
                    "(" + element.getFileName() + ":" + element.getLineNumber() + ")");
        }
    }
}