package mutex;

import java.util.HashMap;
import java.util.Map;

public class Token {
    private final Map<Integer, Integer> LN;

    public Token(int serventCount) {
        LN = new HashMap<>();
        for (int i = 0; i < serventCount; i++) {
            LN.put(i, 0);
        }
    }

    public Map<Integer, Integer> getLN() {
        return LN;
    }
}