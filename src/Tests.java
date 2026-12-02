import java.util.*;

// Runs the PDF's sample cases without console input.
public class Tests {
    static List<Process> tc1() {
        return new ArrayList<>(List.of(new Process("P1",0,4,2), new Process("P2",1,7,3), new Process("P3",3,2,1)));
    }
    static List<Process> tc2() {
        return new ArrayList<>(List.of(new Process("P1",0,5,4), new Process("P2",1,6,2), new Process("P3",4,4,3)));
    }
    static void show(String title, Scheduler s, List<Process> ps, int q, int cs) {
        System.out.println("##### " + title + "  (Q=" + q + ", CS=" + cs + ")");
        Result r = s.run(ps, q, cs);
        Metrics.calculate(r.processes);
        for (String l : r.timeline) System.out.println(l);
        Metrics.printTable(r.processes);
    }
    public static void main(String[] a) {
        int[][] cfg = {{3, 0}, {3, 1}, {4, 1}};
        for (int t = 1; t <= 3; t++) {
            int q = cfg[t - 1][0], cs = cfg[t - 1][1];
            show("TC" + t + " SJF", new SJFScheduler(), Experiment.tc(t), q, cs);
            show("TC" + t + " ACS", new ACSScheduler(), Experiment.tc(t), q, cs);
        }
    }
}
