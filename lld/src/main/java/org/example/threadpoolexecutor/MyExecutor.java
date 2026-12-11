package org.example.threadpoolexecutor;

import java.util.List;
import java.util.concurrent.TimeUnit;

public interface MyExecutor {
  void execute(Runnable task);

  void shutdown();

  List<Runnable> shutdownNow();

  boolean isShutdown();

  boolean isTerminated();

  boolean awaitTermination(long timeout, TimeUnit unit)
    throws InterruptedException;
}
