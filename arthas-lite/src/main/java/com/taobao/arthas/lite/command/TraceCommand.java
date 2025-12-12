package com.taobao.arthas.lite.command;

import org.apache.commons.cli.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Trace command implementation
 */
public class TraceCommand {
    private static final Logger logger = LoggerFactory.getLogger(TraceCommand.class);

    public void execute(String[] args) throws ParseException {
        Options options = new Options();
        options.addOption("h", "help", false, "Print help information");

        CommandLineParser parser = new DefaultParser();
        CommandLine cmd = parser.parse(options, args);

        if (cmd.hasOption("h")) {
            printHelp();
            return;
        }

        if (cmd.getArgs().length < 2) {
            System.err.println("Missing required arguments: class-pattern and method-pattern");
            printHelp();
            return;
        }

        String classPattern = cmd.getArgs()[0];
        String methodPattern = cmd.getArgs()[1];

        try {
            // The agent should be started with -javaagent parameter
            logger.info("Trace agent should be started with -javaagent parameter");
            logger.info("Example: java -javaagent:arthas-lite.jar={} {} -jar demo.jar", classPattern, methodPattern);
        } catch (Exception e) {
            logger.error("Trace failed", e);
        }
    }

    private void printHelp() {
        System.out.println("Usage: trace <class-pattern> <method-pattern>");
        System.out.println();
        System.out.println("Options:");
        System.out.println("  -h, --help: Print help information");
        System.out.println("  class-pattern: Class name pattern to match");
        System.out.println("  method-pattern: Method name pattern to match");
        System.out.println("  Note: This command requires starting the JVM with -javaagent parameter");
    }
}
