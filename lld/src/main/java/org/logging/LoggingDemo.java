package org.logging;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

enum Level {
  TRACE(0),
  DEBUG(10),
  INFO(20),
  WARN(30),
  ERROR(40);

  final int order;

  Level(int order) {
    this.order = order;
  }
}

interface LogMessage {
  String msg();

  Level logLevel();
}

class TextMessage implements LogMessage {
  private final String msg;
  private final Level level;

  public TextMessage(String msg, Level level) {
    this.msg = msg;
    this.level = level;
  }

  @Override
  public String msg() {
    return msg;
  }

  @Override
  public Level logLevel() {
    return level;
  }
}

interface Transform {
  LogMessage transform(LogMessage msg);
}

abstract class Formatter implements Transform {}

class SimpleTextFormatter extends Formatter {
  @Override
  public LogMessage transform(LogMessage msg) {
    return msg;
  }
}

abstract class Anonymizer implements Transform {}

class SimpleAnonymizer extends Anonymizer {
  @Override
  public LogMessage transform(LogMessage msg) {
    return msg;
  }
}

interface LoggingClient {
  Level level();

  void log(LogMessage msg);
}

interface LogAppender {
  void append(LogMessage logMessage);
}

class ConsoleLogAppender implements LogAppender {
  private final Queue<LogMessage> messageQueue = new ArrayDeque<>();
  private final ReentrantLock lock = new ReentrantLock();
  private final Condition messageQueueNotEmpty = lock.newCondition();

  public ConsoleLogAppender() {
    CompletableFuture.runAsync(this::consume);
  }

  private void consume() {
    try {
      while (true) {
        lock.lockInterruptibly();
        LogMessage logMessage;

        try {
          while (messageQueue.isEmpty()) {
            messageQueueNotEmpty.await();
          }
          logMessage = messageQueue.poll();
        } finally {
          lock.unlock();
        }

        System.out.println(logMessage.msg());
      }
    } catch (InterruptedException e) {
      System.err.println(e);
    }
  }

  @Override
  public void append(LogMessage logMessage) {
    lock.lock();
    try {
      messageQueue.add(logMessage);
      messageQueueNotEmpty.signal();
    } finally {
      lock.unlock();
    }
  }
}

class ConsoleLogAppenderOptimized implements LogAppender {
  private final BlockingQueue<LogMessage> messageQueue = new ArrayBlockingQueue<>(30_000);

  public ConsoleLogAppenderOptimized() {
    CompletableFuture.runAsync(this::consume);
  }

  private void consume() {
    try {
      while (true) {
        LogMessage logMessage = messageQueue.poll(5000, TimeUnit.MILLISECONDS);
        assert logMessage != null;
        System.out.println(logMessage.msg());
      }
    } catch (InterruptedException e) {
      System.err.println(e);
    }
  }

  @Override
  public void append(LogMessage logMessage) {
    messageQueue.add(logMessage);
  }
}

class LoggingClientBuilder {
  public static LoggingClient loggingClient(
      Level level, Formatter formatter, Anonymizer anonymizer, LogAppender logAppender) {

    return new LoggingClient() {
      @Override
      public Level level() {
        return level;
      }

      @Override
      public void log(LogMessage msg) {
        if (level.order <= msg.logLevel().order) {
          logAppender.append(formatter.transform(anonymizer.transform(msg)));
        }
      }
    };
  }
}

public class LoggingDemo {
  public static void main(String[] args) throws InterruptedException {

    LoggingClient loggingClient =
        LoggingClientBuilder.loggingClient(
            Level.INFO,
            new SimpleTextFormatter(),
            new SimpleAnonymizer(),
            new ConsoleLogAppenderOptimized());

    loggingClient.log(new TextMessage(" info log", Level.INFO));
    loggingClient.log(new TextMessage(" trace log", Level.TRACE));
    loggingClient.log(new TextMessage(" warn log", Level.WARN));
    loggingClient.log(new TextMessage(" debug log", Level.DEBUG));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
    loggingClient.log(new TextMessage(" err log", Level.ERROR));
  }
}
