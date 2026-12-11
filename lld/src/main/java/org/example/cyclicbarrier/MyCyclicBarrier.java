package org.example.cyclicbarrier;

import java.util.Optional;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class MyCyclicBarrier implements Barrier {
  private static class Generation {
    boolean broken;

    public Generation(boolean broken) {
      this.broken = broken;
    }
  }

  private final ReentrantLock lock = new ReentrantLock();
  private final Condition allNotArrived = lock.newCondition();
  private int remaining;
  private final int maxThreads;
  private Generation generation;
  private Runnable barrierCallback;

  public MyCyclicBarrier(int maxThreads, Optional<Runnable> barrierCallback) {
    if (maxThreads <= 0) {
      throw new IllegalArgumentException("maxThreads can not be zero or negative");
    }
    this.maxThreads = maxThreads;
    barrierCallback.ifPresent(c -> this.barrierCallback = c);
    generation = new Generation(false);
    remaining = maxThreads;
  }

  private void nextGeneration() {
    remaining = maxThreads;
    generation = new Generation(false);
    allNotArrived.signalAll();
  }

  private void breakTheBarrier() {
    remaining = maxThreads;
    generation.broken = true;
    allNotArrived.signalAll();
  }

  private void tripBarrier() {
    boolean success = false;

    try {
      if (barrierCallback != null) {
        barrierCallback.run();
      }

      nextGeneration();
      success = true;
    } finally {
      if (!success) {
        breakTheBarrier();
      }
    }
  }

  @Override
  public int await() throws InterruptedException, BrokenBarrierException {
    lock.lockInterruptibly();

    try {
      if (generation.broken) {
        throw new BrokenBarrierException();
      }

      int position = --remaining;
      Generation currentGen = generation;

      if (position == 0) {
        tripBarrier();
        return 0;
      }

      while (generation == currentGen && !currentGen.broken) {
        try {
          allNotArrived.await();
        } catch (InterruptedException e) {
          if (currentGen == generation && !currentGen.broken) {
            breakTheBarrier();
            throw e;
          }

          Thread.currentThread().interrupt();
        }
      }

      if (currentGen.broken) {
        throw new BrokenBarrierException();
      }

      return position;
    } finally {
      lock.unlock();
    }
  }

  @Override
  public int await(long timeout, TimeUnit unit)
      throws InterruptedException, BrokenBarrierException, TimeoutException {

    long remainingTime = unit.toNanos(timeout);
    long startTime = System.nanoTime();

    lock.lockInterruptibly();

    try {
      Generation currentGen = generation;
      if (currentGen.broken) {
        throw new BrokenBarrierException();
      }

      int position = --remaining;

      if (position == 0) {
        tripBarrier();
        return 0;
      }

      remainingTime -= (System.nanoTime() - startTime);

      while (generation == currentGen && !generation.broken) {
        if (remainingTime <= 0) {
          breakTheBarrier();
          throw new TimeoutException();
        }

        try {
          remainingTime = allNotArrived.awaitNanos(remainingTime);
        } catch (InterruptedException e) {
          if (currentGen == generation && !currentGen.broken) {
            breakTheBarrier();
            throw e;
          }

          Thread.currentThread().interrupt();
        }
      }

      if (currentGen.broken) {
        throw new BrokenBarrierException();
      }

      return position;
    } finally {
      lock.unlock();
    }
  }

  @Override
  public void reset() {
    lock.lock();

    try {
      breakTheBarrier();
      nextGeneration();
    } finally {
      lock.unlock();
    }
  }

  @Override
  public boolean isBroken() {
    lock.lock();

    try {
      return generation.broken;
    } finally {
      lock.unlock();
    }
  }

  @Override
  public int getNumberWaiting() {
    lock.lock();

    try {
      return maxThreads - remaining;
    } finally {
      lock.unlock();
    }
  }
}
