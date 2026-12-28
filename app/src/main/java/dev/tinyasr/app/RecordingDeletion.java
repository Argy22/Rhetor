package dev.tinyasr.app;

import java.io.File;
import java.io.IOException;

final class RecordingDeletion {
    // Only the private audio files shown when the user confirmed, never a recursive delete.
    static int remove(File directory, File[] snapshot) {
        int failed = 0;
        for (File file : snapshot) {
            try {
                String name = file.getName();
                if (!(name.endsWith(".ogg") || name.endsWith(".wav"))
                        || !directory.equals(file.getParentFile())
                        || !directory.getCanonicalFile().equals(file.getCanonicalFile().getParentFile())
                        || !file.isFile() || !file.delete()) failed++;
            } catch (IOException | SecurityException error) { failed++; }
        }
        return failed;
    }
}
