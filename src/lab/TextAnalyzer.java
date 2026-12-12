package lab;

/** Interface (syllabus: abstraction / interfaces, default methods, functional style). */
public interface TextAnalyzer {

    String name();

    String analyze(String text);

    default String describe() {
        return name() + " analyzer";
    }
}
