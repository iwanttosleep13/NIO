import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.AsynchronousFileChannel;
import java.nio.file.*;
import static java.nio.file.StandardOpenOption.*;

public class NioFileCopier {
    static void check(Path from, Path to) throws IOException {
        if (Files.exists(to) && Files.isSameFile(from, to)) {
            throw new IOException("один и тот же файл");
        }
    }

    static void copySync(Path from, Path to) throws IOException {
        check(from, to);
        try (FileChannel in = FileChannel.open(from, READ);
             FileChannel out = FileChannel.open(to, WRITE, CREATE, TRUNCATE_EXISTING)) {
            ByteBuffer buffer = ByteBuffer.allocate(8192);
            while (in.read(buffer) != -1) {
                buffer.flip();
                while (buffer.hasRemaining()) out.write(buffer);
                buffer.clear();
            }
        }
    }

    static void copyAsync(Path from, Path to) throws Exception {
        check(from, to);
        try (AsynchronousFileChannel in = AsynchronousFileChannel.open(from, READ);
             AsynchronousFileChannel out = AsynchronousFileChannel.open(to, WRITE, CREATE, TRUNCATE_EXISTING)) {
            ByteBuffer buffer = ByteBuffer.allocate(8192);
            long pos = 0;
            // get ждёт окончания отдельной операции
            while (in.read(buffer, pos).get() != -1) {
                buffer.flip();
                while (buffer.hasRemaining()) {
                    pos += out.write(buffer, pos).get();
                }
                buffer.clear();
            }
        }
    }
}
