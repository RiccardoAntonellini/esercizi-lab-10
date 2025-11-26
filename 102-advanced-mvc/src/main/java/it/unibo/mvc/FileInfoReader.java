package it.unibo.mvc;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;

public class FileInfoReader {
    private final String filepath;

    public FileInfoReader(final String path) {
        this.filepath = path;
    }

    public Map<String, Integer> read() throws IOException {
        final Map<String, Integer> fileInfo = new HashMap<>();
        final InputStream is = getClass().getClassLoader().getResourceAsStream(filepath);
        if (is == null) {
            throw new FileNotFoundException("file not found at resources :"+filepath);
        }
        try (final BufferedReader input = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while((line = input.readLine()) != null){
                final StringTokenizer strtok = new StringTokenizer(line, ":");
                final String skey = strtok.nextToken().trim();
                final String svalue = strtok.nextToken().trim();
                fileInfo.put(skey, Integer.parseInt(svalue));
            }
        }
        return fileInfo;
    }
}
