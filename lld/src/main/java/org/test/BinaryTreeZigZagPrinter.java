package org.test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 *    1
 *
 *   2 3
 *
 * 4 5 6 7
 *
 *
 * --------------------
 *  1 3 2 4 5 6 7
 *  1 2 3 7 6 5 4
 *
 * --------------------
 *
 * queue = []
 * direction = 0 // 0 LtR 1 RtL
 *
 * queue.add(root)
 *
 * while (queue is not empty) {
 *   Queue nextLevelQueue = []
 *   // based on direction proces and insert to NLQ
 *   // alter the direction
 *
 * }
 *
 *
 */
public class BinaryTreeZigZagPrinter {

  static class TreeNode {
    int data;
    TreeNode left;
    TreeNode right;

    public TreeNode(int data) {
      this.data = data;
    }
  }

  public static void printZigzag(TreeNode root) {
    if (root  == null) return;

    ArrayDeque<TreeNode> queue = new ArrayDeque<>();
    int direction = 0;
    queue.add(root);
    while (!queue.isEmpty()) {
      ArrayDeque<TreeNode> nextLevelQueue = new ArrayDeque<>();

      while (!queue.isEmpty()) {
        TreeNode polledNode = (direction == 0 ? queue.removeFirst() : queue.removeLast());
        System.out.println(polledNode.data);

        if (direction == 0) {
          if (polledNode.left != null) {
            nextLevelQueue.add(polledNode.left);
          }
          if (polledNode.right != null) {
            nextLevelQueue.add(polledNode.right);
          }
        } else {
          if (polledNode.right != null) {
            nextLevelQueue.add(polledNode.right);
          }
          if (polledNode.left != null) {
            nextLevelQueue.add(polledNode.left);
          }
        }
      }

      direction = 1 - direction;
      queue = nextLevelQueue;
    }
  }

  public static void main(String[] args){

  }
}
