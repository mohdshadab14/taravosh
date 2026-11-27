package learning._090_junit5_fundamentals.assignments;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class WordCounter {

    /** Counts whitespace separated words in a text file. An empty file has 0 words. */
    public long countWords(Path file) throws IOException {
        String content = Files.readString(file).trim();
        if (content.isEmpty()) return 0;
        return content.split("\\s+").length;
    }
}
