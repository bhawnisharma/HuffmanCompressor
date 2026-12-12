package lab;

import algorithm.HuffmanDecoder;
import algorithm.HuffmanEncoder;
import model.CompressionRecord;
import model.CompressionResult;
import util.JsonUtil;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Java Lab: every method here maps to a topic in the course plan.
 * It only READS existing data, so the database and the old code stay untouched.
 */
public class LabEngine {

    public static final int MAX_BATCH = 12;
    public static final int MAX_TEXT = 2000;

    // ---------- validation (custom checked exception) ----------

    public static String requireText(String text) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException("Please enter some text first.");
        }
        if (text.length() > MAX_TEXT) {
            throw new InvalidInputException("Text is too long (max " + MAX_TEXT + " characters).");
        }
        return text;
    }

    public static List<String> splitLines(String raw) throws InvalidInputException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidInputException("Enter at least one line of text.");
        }
        List<String> lines = new ArrayList<>();
        StringTokenizer st = new StringTokenizer(raw, "\r\n");
        while (st.hasMoreTokens()) {
            String line = st.nextToken().trim();
            if (!line.isEmpty()) lines.add(requireText(line));
        }
        if (lines.isEmpty()) throw new InvalidInputException("Enter at least one line of text.");
        if (lines.size() > MAX_BATCH) {
            throw new InvalidInputException("Maximum " + MAX_BATCH + " lines per batch.");
        }
        return lines;
    }

    // ---------- 1. Collections + Streams + Lambdas + Generics ----------

    public static String insights(List<CompressionRecord> records) {

        int count = records.size();
        double avg = records.stream().mapToDouble(CompressionRecord::getSavedPercent).average().orElse(0);
        long totalOriginal = records.stream().mapToLong(CompressionRecord::getOriginalBits).sum();
        long totalCompressed = records.stream().mapToLong(CompressionRecord::getCompressedBits).sum();

        // Comparator + sorted + limit + skip (stream pipeline)
        Comparator<CompressionRecord> bySaved =
                Comparator.comparingDouble(CompressionRecord::getSavedPercent).reversed();
        List<CompressionRecord> ranked = records.stream().sorted(bySaved).collect(Collectors.toList());
        List<CompressionRecord> top = ranked.stream().limit(5).collect(Collectors.toList());
        List<CompressionRecord> others = ranked.stream().skip(5).limit(5).collect(Collectors.toList());

        // Generic Pair + PriorityQueue (min-heap keeps the 3 longest texts)
        PriorityQueue<Pair<Integer, Integer>> heap = new PriorityQueue<>();
        for (CompressionRecord r : records) {
            heap.add(new Pair<>(r.getOriginalText().length(), r.getId()));
            if (heap.size() > 3) heap.poll();
        }
        List<Pair<Integer, Integer>> longest = new ArrayList<>(heap);
        longest.sort(Pair.byKeyDescending());

        // groupingBy into a TreeMap (sorted buckets)
        Map<String, Long> buckets = records.stream().collect(Collectors.groupingBy(
                r -> r.getSavedPercent() < 25 ? "0-25%"
                        : r.getSavedPercent() < 50 ? "25-50%"
                        : r.getSavedPercent() < 75 ? "50-75%" : "75-100%",
                TreeMap::new, Collectors.counting()));

        // HashSet (unique) -> TreeSet (sorted) of every character used, via Iterator
        Set<Character> unique = new HashSet<>();
        for (CompressionRecord r : records) {
            for (char c : r.getOriginalText().toCharArray()) unique.add(c);
        }
        TreeSet<Character> sortedChars = new TreeSet<>(unique);
        StringBuilder chars = new StringBuilder();
        Iterator<Character> it = sortedChars.iterator();
        while (it.hasNext() && chars.length() < 60) {
            char c = it.next();
            if (!Character.isWhitespace(c)) chars.append(c);
        }

        // Word frequency: HashMap -> sorted LinkedHashMap
        Map<String, Integer> words = new java.util.HashMap<>();
        for (CompressionRecord r : records) {
            StringTokenizer st = new StringTokenizer(r.getOriginalText().toLowerCase(), " \t\n\r,.;:!?\"'()");
            while (st.hasMoreTokens()) words.merge(st.nextToken(), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> sortedWords = new ArrayList<>(words.entrySet());
        sortedWords.sort((a, b) -> {
            int byCount = Integer.compare(b.getValue(), a.getValue());
            return byCount != 0 ? byCount : a.getKey().compareTo(b.getKey());
        });
        Map<String, Integer> topWords = new LinkedHashMap<>();
        for (int i = 0; i < sortedWords.size() && i < 6; i++) {
            topWords.put(sortedWords.get(i).getKey(), sortedWords.get(i).getValue());
        }

        // Deque used as a "recent activity" stack (newest first)
        Deque<Integer> recent = new ArrayDeque<>();
        for (CompressionRecord r : records) recent.addLast(r.getId());
        List<Integer> recentIds = new ArrayList<>(recent).stream().limit(5).collect(Collectors.toList());

        StringBuilder sb = new StringBuilder("{");
        sb.append("\"count\":").append(count)
          .append(",\"avgSaved\":").append(round(avg))
          .append(",\"totalOriginal\":").append(totalOriginal)
          .append(",\"totalCompressed\":").append(totalCompressed)
          .append(",\"top\":").append(recordList(top))
          .append(",\"next\":").append(recordList(others))
          .append(",\"longest\":[");
        boolean first = true;
        for (Pair<Integer, Integer> p : longest) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"id\":").append(p.getValue()).append(",\"length\":").append(p.getKey()).append("}");
        }
        sb.append("],\"buckets\":{");
        first = true;
        for (Map.Entry<String, Long> e : buckets.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append(JsonUtil.quote(e.getKey())).append(":").append(e.getValue());
        }
        sb.append("},\"words\":[");
        first = true;
        for (Map.Entry<String, Integer> e : topWords.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"word\":").append(JsonUtil.quote(e.getKey()))
              .append(",\"count\":").append(e.getValue()).append("}");
        }
        sb.append("],\"chars\":").append(JsonUtil.quote(chars.toString()))
          .append(",\"recent\":").append(recentIds.toString())
          .append(",\"generic\":").append(JsonUtil.quote(
                  "Pair.maxOf = " + Pair.maxOf(records.stream().map(CompressionRecord::getId).collect(Collectors.toList()))
                  + ", Pair.sum(savedPercent) = " + round(Pair.sum(
                          records.stream().map(CompressionRecord::getSavedPercent).collect(Collectors.toList())))))
          .append("}");
        return sb.toString();
    }

    private static String recordList(List<CompressionRecord> list) {
        StringBuilder sb = new StringBuilder("[");
        for (CompressionRecord r : list) {
            if (sb.length() > 1) sb.append(",");
            String t = r.getOriginalText();
            if (t.length() > 24) t = t.substring(0, 24) + "...";
            sb.append("{\"id\":").append(r.getId())
              .append(",\"text\":").append(JsonUtil.quote(t))
              .append(",\"saved\":").append(round(r.getSavedPercent())).append("}");
        }
        return sb.append("]").toString();
    }

    private static double round(double v) {
        return Math.round(v * 100) / 100.0;
    }

    // ---------- 2. OOP: polymorphism + strings ----------

    public static String analyze(String text) throws InvalidInputException {
        requireText(text);
        StringBuilder sb = new StringBuilder("{\"results\":[");
        boolean first = true;
        for (TextAnalyzer a : Analyzers.all()) {          // polymorphic call
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"name\":").append(JsonUtil.quote(a.name()))
              .append(",\"info\":").append(JsonUtil.quote(a.describe()))
              .append(",\"value\":").append(JsonUtil.quote(a.analyze(text))).append("}");
        }
        String reversed = new StringBuilder(text).reverse().toString();
        sb.append("],\"reversed\":").append(JsonUtil.quote(reversed))
          .append(",\"upper\":").append(JsonUtil.quote(text.toUpperCase()))
          .append(",\"length\":").append(text.length()).append("}");
        return sb.toString();
    }

    // ---------- 3. Multithreading: ExecutorService, Callable, synchronized ----------

    private static final class Counter {
        private int value;
        synchronized int next() { return ++value; }          // atomicity + visibility
    }

    public static String batch(List<String> texts) throws InvalidInputException {
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(4, texts.size()));
        Counter done = new Counter();
        List<Future<String>> futures = new ArrayList<>();
        long start = System.nanoTime();
        try {
            for (String text : texts) {
                Callable<String> job = () -> {
                    HuffmanEncoder enc = new HuffmanEncoder();
                    CompressionResult r = enc.encode(text);
                    String back = new HuffmanDecoder().decode(r.getEncodedBits(), r.getCodeTable());
                    int order = done.next();
                    String t = text.length() > 28 ? text.substring(0, 28) + "..." : text;
                    return "{\"text\":" + JsonUtil.quote(t)
                            + ",\"thread\":" + JsonUtil.quote(Thread.currentThread().getName())
                            + ",\"finishedAs\":" + order
                            + ",\"originalBits\":" + r.getOriginalBits()
                            + ",\"compressedBits\":" + r.getCompressedBits()
                            + ",\"saved\":" + round(r.getSavedPercent())
                            + ",\"lossless\":" + back.equals(text) + "}";
                };
                futures.add(pool.submit(job));
            }
            StringBuilder sb = new StringBuilder("{\"jobs\":[");
            for (int i = 0; i < futures.size(); i++) {
                if (i > 0) sb.append(",");
                try {
                    sb.append(futures.get(i).get(10, TimeUnit.SECONDS));
                } catch (ExecutionException | java.util.concurrent.TimeoutException e) {
                    sb.append("{\"text\":\"failed\",\"thread\":\"-\",\"finishedAs\":0,\"originalBits\":0,"
                            + "\"compressedBits\":0,\"saved\":0,\"lossless\":false}");
                }
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            return sb.append("],\"elapsedMs\":").append(ms)
                     .append(",\"threads\":").append(Math.min(4, texts.size())).append("}").toString();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InvalidInputException("Batch was interrupted.");
        } finally {
            pool.shutdown();
        }
    }

    // ---------- 4. wait()/notify(): producer-consumer pipeline ----------

    public static String pipeline(List<String> texts) throws InvalidInputException {
        BoundedBuffer<String> buffer = new BoundedBuffer<>(2);
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        final String POISON = "\u0000END";

        Thread producer = new Thread(() -> {
            try {
                for (String t : texts) {
                    buffer.put(t);
                    log.add("Producer put: " + shorten(t));
                }
                buffer.put(POISON);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");

        Thread consumer = new Thread(() -> {
            HuffmanEncoder enc = new HuffmanEncoder();
            try {
                while (true) {
                    String t = buffer.take();
                    if (POISON.equals(t)) break;
                    CompressionResult r = enc.encode(t);
                    log.add("Consumer encoded " + shorten(t) + " -> " + r.getCompressedBits()
                            + " bits (" + round(r.getSavedPercent()) + "% saved)");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "consumer");

        producer.start();
        consumer.start();
        try {
            producer.join();
            consumer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InvalidInputException("Pipeline was interrupted.");
        }

        StringBuilder sb = new StringBuilder("{\"log\":[");
        synchronized (log) {
            boolean first = true;
            for (String line : log) {
                if (!first) sb.append(",");
                first = false;
                sb.append(JsonUtil.quote(line));
            }
        }
        return sb.append("]}").toString();
    }

    private static String shorten(String t) {
        return t.length() > 22 ? "\"" + t.substring(0, 22) + "...\"" : "\"" + t + "\"";
    }

    // ---------- 5. Thread lifecycle demo ----------

    public static String threadStates() {
        List<String> steps = new ArrayList<>();
        final Object lock = new Object();
        final Object waitLock = new Object();

        Thread sleeper = new Thread(() -> {
            try { Thread.sleep(300); } catch (InterruptedException ignored) { }
        }, "sleeper");

        Thread blocked = new Thread(() -> {
            synchronized (lock) { /* needs the lock held by main */ }
        }, "blocked");

        Thread waiter = new Thread(() -> {
            synchronized (waitLock) {
                try { waitLock.wait(); } catch (InterruptedException ignored) { }
            }
        }, "waiter");

        Thread daemon = new Thread(() -> {
            try { Thread.sleep(50); } catch (InterruptedException ignored) { }
        }, "daemon-worker");
        daemon.setDaemon(true);
        daemon.setPriority(Thread.MIN_PRIORITY);

        try {
            steps.add("sleeper created -> " + sleeper.getState());
            sleeper.start();
            Thread.sleep(80);
            steps.add("sleeper after sleep(300) -> " + sleeper.getState());

            synchronized (lock) {
                blocked.start();
                Thread.sleep(80);
                steps.add("blocked while main holds the lock -> " + blocked.getState());
            }
            blocked.join();
            steps.add("blocked after join() -> " + blocked.getState());

            waiter.start();
            Thread.sleep(80);
            steps.add("waiter inside wait() -> " + waiter.getState());
            synchronized (waitLock) { waitLock.notify(); }
            waiter.join();
            steps.add("waiter after notify() and join() -> " + waiter.getState());

            sleeper.join();
            steps.add("sleeper after finishing -> " + sleeper.getState());

            daemon.start();
            steps.add("daemon thread: isDaemon=" + daemon.isDaemon() + ", priority=" + daemon.getPriority());
            daemon.interrupt();
            daemon.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            steps.add("interrupted");
        }

        StringBuilder sb = new StringBuilder("{\"steps\":[");
        for (int i = 0; i < steps.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(JsonUtil.quote(steps.get(i)));
        }
        return sb.append("]}").toString();
    }

    // ---------- 6. File handling: BufferedWriter (CSV export) ----------

    public static File writeCsv(List<CompressionRecord> records) throws IOException {
        File file = File.createTempFile("huffman-history-", ".csv");
        try (BufferedWriter out = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            out.write("id,text,original_bits,compressed_bits,saved_percent,created_at");
            out.newLine();
            for (CompressionRecord r : records) {
                out.write(r.getId() + "," + csv(r.getOriginalText()) + "," + r.getOriginalBits() + ","
                        + r.getCompressedBits() + "," + round(r.getSavedPercent()) + ","
                        + (r.getCreatedAt() == null ? "" : r.getCreatedAt().toString()));
                out.newLine();
            }
        }
        return file;
    }

    private static String csv(String s) {
        String clean = s.replace("\r", " ").replace("\n", " ").replace("\"", "\"\"");
        return "\"" + clean + "\"";
    }
}