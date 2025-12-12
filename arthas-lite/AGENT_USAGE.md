# Arthas Lite Agent Usage Guide

## Overview

Arthas Lite is a lightweight Java agent that provides method tracing and thread inspection capabilities similar to Arthas.

## Features

- **Thread Inspection**: View thread stacks, states, and CPU usage
- **Method Tracing**: Trace method calls and measure execution time
- **Low Overhead**: Efficient bytecode instrumentation with minimal performance impact

## Prerequisites

- JDK 1.8 or later
- Maven for building the project

## Building the Agent

1. Clone or download the Arthas Lite project
2. Navigate to the project directory
3. Build using Maven:
```bash
mvn clean package
```
4. The agent JAR file will be created in `target/arthas-lite-3.6.0-SNAPSHOT.jar`

## Using the Agent

### Method 1: Start with -javaagent parameter

The primary way to use the agent is to specify it when starting your Java application:

```bash
java -javaagent:arthas-lite-3.6.0-SNAPSHOT.jar=<class-pattern> <method-pattern> -jar your-application.jar
```

**Example:**
```bash
java -javaagent:arthas-lite-3.6.0-SNAPSHOT.jar=com.taobao.arthas.lite.demo.TestClass executeTask -jar arthas-lite-demo-1.0.0-SNAPSHOT.jar
```

### Method 2: Attach to a running process (coming soon)

## Command Line Usage

### Thread Command

View all threads:
```bash
java -jar arthas-lite-3.6.0-SNAPSHOT.jar thread
```

View specific thread by ID:
```bash
java -jar arthas-lite-3.6.0-SNAPSHOT.jar thread <thread-id>
```

### Trace Command

The trace command now requires using the -javaagent parameter. See Method 1 above.

## Troubleshooting

### "Failed to find Premain-Class manifest attribute"

**Cause:** The agent JAR file is not properly built with the required manifest attributes.

**Solution:**
1. Ensure the pom.xml file includes the correct manifest configuration in the shade plugin
2. Rebuild the project with `mvn clean package`

### "Agent library failed to init: instrument"

**Cause:** The agent cannot be loaded by the JVM.

**Solution:**
1. Check that the JDK version is 1.8 or later
2. Verify the agent JAR file path is correct
3. Ensure the agent JAR file is not corrupted

### No trace output

**Cause:** The class or method pattern may not match any loaded classes.

**Solution:**
1. Check that the class and method names are correct
2. Use simpler patterns (e.g., "*TestClass*" instead of "com.taobao.arthas.lite.demo.TestClass")
3. Check the agent logs for more information

## Logging

The agent uses SLF4J for logging. By default, logs are printed to the console.

To configure logging, add a logging framework implementation (e.g., logback, log4j) to your application's classpath.

## Limitations

- The agent can only trace methods that are loaded after the agent is attached
- Some methods may not be traceable due to security restrictions
- The agent may interfere with other Java agents or bytecode manipulation tools

## License

Apache License 2.0
