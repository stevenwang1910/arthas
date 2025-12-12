# Arthas Lite - 轻量级 Java 诊断工具

Arthas Lite 是基于 Alibaba Arthas 构建的轻量级 Java 诊断工具，专注于线程检测和方法调用跟踪功能。

## 功能特性

1. **线程检测**：查看线程栈信息，帮助定位线程阻塞、死锁等问题
2. **方法调用跟踪**：使用 AOP/instrumentation 技术实现方法执行耗时统计
3. **轻量级设计**：仅保留核心功能，体积小巧，启动快速

## 快速开始

### 编译项目

```bash
mvn clean package -DskipTests
```

### 运行示例程序

```bash
java -cp target/arthas-lite-4.1.3.jar com.taobao.arthas.lite.demo.MathGame
```

### 启动 Arthas Lite

在另一个终端中执行：

```bash
java -jar target/arthas-lite-4.1.3.jar
```

### 使用线程检测命令

```bash
# 查看所有线程
thread

# 查看指定线程（线程ID）
thread 1
```

### 使用方法跟踪命令

```bash
# 跟踪 MathGame 类的所有方法
trace com.taobao.arthas.lite.demo.MathGame

# 跟踪 MathGame 类的 primeFactors 方法
trace com.taobao.arthas.lite.demo.MathGame primeFactors

# 限制跟踪次数为 10 次
trace com.taobao.arthas.lite.demo.MathGame primeFactors -limit 10
```

## 命令说明

### thread 命令

打印线程栈信息，支持以下参数：
- 无参数：打印所有线程的栈信息
- <threadId>：打印指定线程ID的栈信息

### trace 命令

跟踪方法执行耗时，支持以下参数：
- <class-pattern>：类名匹配模式
- <method-pattern>：方法名匹配模式（可选）
- -limit <count>：限制跟踪次数（默认不限制）

## 技术实现

1. **线程检测**：通过 Java ThreadMXBean API 获取线程信息和栈轨迹
2. **方法调用跟踪**：使用 ByteBuddy 字节码操作库实现运行时方法增强
3. **CLI 交互**：基于 Termd 库实现命令行交互界面

## 示例输出

### thread 命令示例

```
"main" Id=1 RUNNABLE
    at java.lang.Thread.sleep(Native Method)
    at com.taobao.arthas.lite.demo.MathGame.run(MathGame.java:24)
    at com.taobao.arthas.lite.demo.MathGame.main(MathGame.java:18)

"GC Daemon" Id=2 DAEMON TIMED_WAITING on java.lang.ref.ReferenceQueue$Lock@1b6d3586
    at java.lang.Object.wait(Native Method)
    at java.lang.ref.ReferenceQueue.remove(ReferenceQueue.java:144)
    at sun.misc.GC$Daemon.run(GC.java:117)
```

### trace 命令示例

```
`---[15.32ms] com.taobao.arthas.lite.demo.MathGame:primeFactors()`
    +---[0.12ms] java.util.Random:nextInt()
    +---[0.08ms] java.util.concurrent.TimeUnit:toMillis()
    +---[10.24ms] java.lang.Thread:sleep()
    `---[4.88ms] com.taobao.arthas.lite.demo.MathGame:isPrime()
```

## 项目结构

```
arthas-lite/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/taobao/arthas/lite/
│   │   │       ├── ArthasLite.java        # 主入口类
│   │   │       ├── ThreadCommand.java     # 线程检测命令
│   │   │       ├── TraceCommand.java      # 方法跟踪命令
│   │   │       └── demo/
│   │   │           └── MathGame.java      # 示例程序
│   │   └── resources/
│   └── test/
├── pom.xml                                # Maven 配置文件
└── README.md                              # 项目说明
```

## 依赖说明

- Arthas Core：提供核心诊断能力
- Arthas Agent：提供字节码增强能力
- ByteBuddy：字节码操作库
- Termd：终端交互库
- JUnit：单元测试框架

## 许可证

Apache License 2.0