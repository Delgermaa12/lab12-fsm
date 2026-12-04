package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Мини bounded model checker: гүн 0..5 хүртэлх БҮХ event-ийн дарааллыг
 * 3 эхлэлийн утгаас (0, 1, 3 бохь) ажиллуулж I1-I3 инвариантыг шалгана.
 * Гүнийг өсгөж хайдаг (iterative deepening) тул эхний олдсон зөрчил = хамгийн богино.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    /** Зөрчигдсөн инвариантын нэр, зөрчилгүй бол null. */
    static String violated(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1 (gumballs >= 0)";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2 (SOLD_OUT <=> gumballs == 0)";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3 (hasCoin <=> READY)";
        return null;
    }

    @Test
    void allSequencesUpToDepth5SatisfyInvariants() {
        int total = 0, nonEmpty = 0, violations = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = (int) Math.pow(EVENTS.length, depth);
            for (int init : INITIAL) {
                for (int code = 0; code < count; code++) {
                    // code-ийг 4-тын тооллоор задлаад дараалал гаргана
                    int[] seq = new int[depth];
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.length) seq[i] = c % EVENTS.length;

                    GumballMachine m = new GumballMachine(init);
                    for (int e : seq) apply(m, e);
                    total++;
                    if (depth > 0) nonEmpty++;

                    String inv = violated(m);
                    if (inv != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = describe(init, seq) + " -> зөрчсөн: " + inv
                                    + " [state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + "]";
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded model checker (гүн 0.." + MAX_DEPTH + ") ===");
        System.out.println("Шалгасан нийт дараалал (хоосныг оруулаад): " + total);
        System.out.println("Шалгасан хоосон бус дараалал: " + nonEmpty);
        System.out.println("Зөрчилтэй дараалал: " + violations);
        System.out.println("Хамгийн богино сөрөг жишээ: " + (shortest == null ? "байхгүй" : shortest));

        assertEquals(0, violations, "Инвариант зөрчигдлөө. Хамгийн богино сөрөг жишээ: " + shortest);
    }

    static String describe(int init, int[] seq) {
        List<String> names = new ArrayList<>();
        for (int e : seq) names.add(EVENTS[e]);
        return "эхний бохь=" + init + ", дараалал=" + names;
    }
}
