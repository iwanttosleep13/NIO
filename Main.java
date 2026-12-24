import java.nio.file.*;
import java.io.*;

public class Main {
    static class CopyThread extends Thread {
        Path from, to;
        boolean done;
        CopyThread(Path from, Path to) {
            this.from = from;
            this.to = to;
        }
        public void run() {
            try {
                NioFileCopier.copyAsync(from, to);
                done = true;
            } catch (Exception e) {
                System.out.println("ошибка: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Path first = Path.of("file1.txt");
        Path second = Path.of("file2.txt");
        if (args.length == 2) {
            first = Path.of(args[0]);
            second = Path.of(args[1]);
        } else {
            for (Path file : new Path[]{first, second}) {
                if (!Files.exists(file)) {
                    try (PrintWriter out = new PrintWriter(file.toFile())) {
                        for (int i = 0; i < 200000; i++) out.println("строка " + i);
                    }
                }
            }
        }
        Path s1 = Path.of("copy_seq_1.txt"), s2 = Path.of("copy_seq_2.txt");
        Path a1 = Path.of("copy_async_1.txt"), a2 = Path.of("copy_async_2.txt");
        // проверяем, что копии не перезапишут исходники
        for (Path dest : new Path[]{s1,s2,a1,a2}) {
            NioFileCopier.check(first, dest);
            NioFileCopier.check(second, dest);
        }
        long start = System.nanoTime();
        NioFileCopier.copySync(first, s1);
        NioFileCopier.copySync(second, s2);
        System.out.println("синхронно: " + (System.nanoTime() - start) / 1000 + " мкс");

        start = System.nanoTime();
        CopyThread t1 = new CopyThread(first, a1);
        CopyThread t2 = new CopyThread(second, a2);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("асинхронно: " + (System.nanoTime() - start) / 1000 + " мкс");
        if (t1.done && t2.done && Files.mismatch(first, s1) == -1 && Files.mismatch(second, s2) == -1
                && Files.mismatch(first, a1) == -1 && Files.mismatch(second, a2) == -1) {
            System.out.println("все четыре копии побайтно совпадают");
        }
    }
}
