import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;
public class ArraySum {
    static class SumTask extends RecursiveTask<Long> {
        int[] a;
        int from, to;
        SumTask(int[] a, int from, int to) {
            this.a = a;
            this.from = from;
            this.to = to;
        }
        protected Long compute() {
            if (to - from < 20) {
                long sum = 0;
                for (int i = from; i < to; i++) sum += a[i];
                return sum;
            }
            int mid = (from + to) / 2;
            SumTask left = new SumTask(a, from, mid);
            SumTask right = new SumTask(a, mid, to);
            left.fork();
            return right.compute() + left.join();
        }
    }
    public static void main(String[] args) {
        int[] a = new int[1_000_000];
        Random random = new Random(42);
        long check = 0;
        for (int i = 0; i < a.length; i++) {
            a[i] = random.nextInt(101);
            check += a[i];
        }
        long sum = ForkJoinPool.commonPool()
                .invoke(new SumTask(a, 0, a.length));
        System.out.println("ForkJoin sum: " + sum);
        System.out.println("Sequential sum: " + check);
    }
}
