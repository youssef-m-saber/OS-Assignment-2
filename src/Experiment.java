import java.io.PrintWriter;
import java.util.*;

// Sweeps Quantum and Context-Switch values over the test cases and writes results.csv
// (used to draw the graphs in the report).
public class Experiment {
    static List<Process> tc(int id) {
        switch (id) {
            case 1: return new ArrayList<>(List.of(new Process("P1",0,4,2), new Process("P2",1,7,3), new Process("P3",3,2,1)));
            case 2: return new ArrayList<>(List.of(new Process("P1",0,5,4), new Process("P2",1,6,2), new Process("P3",4,4,3)));
            default: return new ArrayList<>(List.of( // mixed interactive + batch workload
                    new Process("P1",0,12,3), new Process("P2",1,2,1), new Process("P3",2,9,4),
                    new Process("P4",3,3,2), new Process("P5",6,15,5), new Process("P6",8,2,1)));
        }
    }

    public static void main(String[] args) throws Exception {
        int[] qs = {1, 2, 3, 4, 6, 8};
        int[] css = {0, 1, 2, 3};
        try (PrintWriter out = new PrintWriter("results.csv")) {
            out.println("testcase,algorithm,Q,CS,avgWaiting,avgTurnaround,avgResponse,utilization");
            for (int t = 1; t <= 3; t++) {
                for (int q : qs) for (int cs : css) {
                    String[] names = {"SJF", "ACS"};
                    Scheduler[] ss = {new SJFScheduler(), new ACSScheduler()};
                    for (int i = 0; i < 2; i++) {
                        List<Process> ps = tc(t);
                        Result r = ss[i].run(ps, q, cs);
                        Metrics.calculate(r.processes);
                        int end = 0, busy = 0;
                        double resp = 0;
                        for (Process p : ps) { end = Math.max(end, p.finish); busy += p.burst; resp += p.response; }
                        out.printf(Locale.US, "%d,%s,%d,%d,%.4f,%.4f,%.4f,%.4f%n", t, names[i], q, cs,
                                Metrics.averageWaiting(ps), Metrics.averageTurnaround(ps), resp / ps.size(),
                                100.0 * busy / end);
                    }
                }
            }
        }
        System.out.println("results.csv written");
    }
}
