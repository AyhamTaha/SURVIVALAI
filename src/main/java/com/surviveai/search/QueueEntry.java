package com.surviveai.search;

/**
 * Priority-queue element for the informed searches. Ordered by priority, then by insertion
 * sequence (FIFO among equals) so results are fully deterministic.
 *
 * @param g cost from the start to this node along this particular route
 */
record QueueEntry<S>(SearchNode<S> node, int g, int priority, long seq) implements Comparable<QueueEntry<S>> {

    @Override
    public int compareTo(QueueEntry<S> other) {
        int c = Integer.compare(priority, other.priority);
        return c != 0 ? c : Long.compare(seq, other.seq);
    }
}
