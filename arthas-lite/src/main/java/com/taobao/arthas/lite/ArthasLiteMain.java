package com.taobao.arthas.lite;

import org.apache.commons.cli.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.taobao.arthas.lite.command.ThreadCommand;
import com.taobao.arthas.lite.command.TraceCommand;

/**
 * Arthas Lite main class
 */
public class ArthasLiteMain {
    private static final Logger logger = LoggerFactory.getLogger(ArthasLiteMain.class);

    public static void main(String[] args) {
        Options options = new Options();
        options.addOption("h", "help", false, "Print help information");

        CommandLineParser parser = new DefaultParser();
        try {
            CommandLine cmd = parser.parse(options, args);

            if (cmd.hasOption("h") || args.length == 0) {
                printHelp();
                return;
            }

            String commandName = args[0];
            String[] commandArgs = new String[args.length - 1];
            System.arraycopy(args, 1, commandArgs, 0, commandArgs.length);

            switch (commandName) {
                case "thread":
                    ThreadCommand threadCommand = new ThreadCommand();
                    threadCommand.execute(commandArgs);
                    break;
                case "trace":
                    TraceCommand traceCommand = new TraceCommand();
                    traceCommand.execute(commandArgs);
                    break;
                default:
                    System.err.println("Unknown command: " + commandName);
                    printHelp();
                    break;
            }
        } catch (ParseException e) {
            logger.error("Error parsing command line arguments", e);
            printHelp();
        } catch (Exception e) {
            logger.error("Error executing command", e);
        }
    }

    private static void printHelp() {
        System.out.println("Arthas Lite - A lightweight version of Arthas");
        System.out.println("Usage: java -jar arthas-lite.jar <command> [options]");
        System.out.println();
        System.out.println("Commands:");
        System.out.println("  thread: Print thread stack traces");
        System.out.println("    Options:");
        System.out.println("      -h, --help: Print help information");
        System.out.println("      <threadId>: Optional thread ID to print stack for");
        System.out.println();
        System.out.println("  trace <class-pattern> <method-pattern>: Trace method execution time");
        System.out.println("    Options:");
        System.out.println("      -h, --help: Print help information");
        System.out.println("      class-pattern: Class name pattern to match");
        System.out.println("      method-pattern: Method name pattern to match");
    }
}
