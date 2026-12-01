package com.surviveai.search;

import com.surviveai.model.GameMap;
import com.surviveai.model.Position;

/** Public test-only bridge so tests in other packages can reuse the package-private helpers. */
public final class SearchTestUtilAccess {
    private SearchTestUtilAccess() {}

    public static GameMap map(String text) {
        return SearchTestUtil.map(text);
    }

    public static Position p(int x, int y) {
        return SearchTestUtil.p(x, y);
    }
}
