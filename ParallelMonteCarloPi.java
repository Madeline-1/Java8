import java.util.Locale;
import java.util.SplittableRandom;
public class ParallelMonteCarloPi {
    public static void main(String[] args) throws InterruptedException {
        int n = Integer.parseInt(args[0]);
        long total = 1_000_000_000L;
        Thread[] threads = new Thread[n];
        long[] hits = new long[n];
        long start = System.nanoTime();
        for (int i = 0; i < n; i++) {
            int id = i;
            threads[i] = new Thread(() -> {
                SplittableRandom random = new SplittableRandom(42 + id);
                long count = total / n + (id < total % n ? 1 : 0);
                long inside = 0;
                for (long j = 0; j < count; j++) {
                    double x = random.nextDouble();
                    double y = random.nextDouble();
                    if (x * x + y * y <= 1) inside++;
                }
                hits[id] = inside;
            });
            threads[i].start();
        }
        long sum = 0;
        for (int i = 0; i < n; i++) {
            threads[i].join();
            sum += hits[i];
        }
        System.out.printf(Locale.US, "PI is %.6f%n", 4.0 * sum / total);
        System.out.println("THREADS " + n);
        System.out.printf(Locale.US, "ITERATIONS %,d%n", total);
        System.out.printf(Locale.US, "TIME %.2fms%n",
                (System.nanoTime() - start) / 1_000_000.0);
    }
}
