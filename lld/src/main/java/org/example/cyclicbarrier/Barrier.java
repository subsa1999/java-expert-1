package org.example.cyclicbarrier;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public interface Barrier {
  int await() throws InterruptedException, BrokenBarrierException;
  int await(long timeout, TimeUnit unit)
    throws InterruptedException, BrokenBarrierException, TimeoutException;
  void reset();
  boolean isBroken();
  int getNumberWaiting();
}
