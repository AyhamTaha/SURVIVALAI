package com.surviveai.search;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A state plus a link to the node it was reached from; following the links rebuilds the path. */
record SearchNode<S>(S state, SearchNode<S> parent) {

    List<S> path() {
        List<S> path = new ArrayList<>();
        for (SearchNode<S> n = this; n != null; n = n.parent) {
            path.add(n.state);
        }
        Collections.reverse(path);
        return path;
    }
}
