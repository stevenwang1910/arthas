# Arthas Lite - 轻量级 Java 诊断工具

Arthas Lite 是基于 Alibaba Arthas 构建的轻量级 Java 诊断工具，专注于线程检测和方法调用跟踪功能。

## 功能特性

1. **thread 命令**: 打印线程栈
2. **trace 命令**: 跟踪方法执行耗时

## 技术实现

- 使用 Java Instrumentation 实现字节码增强
- 使用 Javassist 进行字节码操作
- 基于 AOP 思想实现方法调用跟踪

## 编译项目

```bash
cd arthas-lite
mvn clean package
```

## Usage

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

The trace command requires starting the JVM with the -javaagent parameter:

```bash
java -javaagent:arthas-lite-3.6.0-SNAPSHOT.jar=<class-pattern> <method-pattern> -jar your-application.jar
```

**Example:**
```bash
java -javaagent:../arthas-lite/target/arthas-lite-3.6.0-SNAPSHOT.jar=com.taobao.arthas.lite.demo.TestClass executeTask -jar arthas-lite-demo-1.0.0-SNAPSHOT.jar
```

For more detailed agent usage instructions, see [AGENT_USAGE.md](./AGENT_USAGE.md)

## 命令说明

### thread 命令

打印线程栈信息。

```bash
thread [options] [<threadId>]
```

**选项**:
- -h, --help: 打印帮助信息
- <threadId>: 可选参数，指定要打印栈信息的线程 ID

### trace 命令

跟踪方法执行耗时。

```bash
trace <class-pattern> <method-pattern>
```

**参数**:
- class-pattern: 类名匹配模式，支持通配符
- method-pattern: 方法名匹配模式，支持通配符

## Example Output

### Thread Command Output
```
Thread ID: 1
Name: main
State: RUNNABLE
Priority: 5
```

### Trace Command Output
```
[TRACE] 2023-10-10 12:00:00 com.taobao.arthas.lite.demo.TestClass.executeTask() executed in 100ms
```
