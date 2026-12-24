# Л/р 9 — Копирование файлов NIO

Системное программирование.

## Запуск

JDK 21: `javac -encoding UTF-8 Main.java NioFileCopier.java`, затем `java Main file1.txt file2.txt`.

## Особенности

Сохранены FileChannel и AsynchronousFileChannel, проверка побайтного совпадения. Без аргументов программа создаёт тестовые файлы.
