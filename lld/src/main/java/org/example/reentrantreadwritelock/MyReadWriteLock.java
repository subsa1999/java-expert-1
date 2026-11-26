package org.example.reentrantreadwritelock;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class MyReadWriteLock implements ReadWriteLock {
  record Writer(Thread thread, Condition condition) {}

  private final ReentrantLock lock = new ReentrantLock();
  private final Condition readModeCondition = lock.newCondition();
  private final ArrayDeque<Writer> writersQueue = new ArrayDeque<>();
  private final Map<Thread, Integer> readers = new HashMap<>();
  private Writer activeWriter;
  private int activeWriteCount;

  private boolean canRead(Thread thread) {
    if (activeWriter.thread == thread) return true;
    if (activeWriter != null) return false;
    if (readers.containsKey(thread)) return true;
    return writersQueue.isEmpty();
  }

  private void signalNextEligibleThreads() {
    if (activeWriter != null) {
      return;
    }

    if (writersQueue.isEmpty()) {
      readModeCondition.signalAll();
    } else if (readers.isEmpty()) {
      writersQueue.peekFirst().condition().signal();
    }
  }

  @Override
  public void readLock() throws InterruptedException {
    lock.lockInterruptibly();

    try {
      Thread currentThread = Thread.currentThread();

      while (!canRead(currentThread)) {
        readModeCondition.await();
      }

      readers.merge(currentThread, 1, Integer::sum);
    } finally {
      lock.unlock();
    }
  }

  @Override
  public void readUnlock() {
    lock.lock();

    try {
      Thread currentThread = Thread.currentThread();

      if (!readers.containsKey(currentThread)) {
        throw new IllegalStateException("The current thread is not holding any readLock");
      }

      readers.merge(currentThread, -1, Integer::sum);
      if (readers.get(currentThread) == 0) {
        readers.remove(currentThread);
      }

      // writers notifications
      if (readers.isEmpty() && activeWriter == null && !writersQueue.isEmpty()) {
        writersQueue.getFirst().condition().signal();
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public void writeLock() throws InterruptedException {
    lock.lockInterruptibly();
    Thread currentThread = Thread.currentThread();
    Writer writer = new Writer(currentThread, lock.newCondition());

    try {
      // write reentrancy
      if (activeWriter != null && activeWriter.thread() == currentThread) {
        activeWriteCount += 1;
        return;
      }

      if (readers.containsKey(currentThread)) {
        throw new IllegalStateException(
            "This thread is a reader thread, can not upgrade to writer");
      }

      writersQueue.addLast(writer);

      while (!readers.isEmpty() || activeWriter != null || writersQueue.getFirst() != writer) {
        writer.condition().await();
      }

      writersQueue.pollFirst();
      activeWriter = writer;
      activeWriteCount = 1;

    } catch (InterruptedException e) {
      writersQueue.remove(writer);
      signalNextEligibleThreads();

      throw e;
    } finally {
      lock.unlock();
    }
  }

  @Override
  public void writeUnlock() {
    lock.lock();

    try {
      Thread currentThread = Thread.currentThread();

      if (activeWriter == null || activeWriter.thread() != currentThread) {
        throw new IllegalMonitorStateException("Current thread does not own the write lock");
      }

      activeWriteCount--;

      if (activeWriteCount > 0) {
        return;
      }

      activeWriter = null;
      signalNextEligibleThreads();
    } finally {
      lock.unlock();
    }
  }
}
