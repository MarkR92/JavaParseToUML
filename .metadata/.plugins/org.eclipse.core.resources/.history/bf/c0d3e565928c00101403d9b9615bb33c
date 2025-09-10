package services;

import java.io.File;
import java.util.List;

public class FileServices {
	
    // Recursively collect all .java files in a folder
    public static void collectJavaFiles(File folder, List<File> javaFiles) {
        for (File f : folder.listFiles()) {
            if (f.isDirectory()) {
                collectJavaFiles(f, javaFiles);
            } else if (f.getName().endsWith(".java")) {
                javaFiles.add(f);
            }
        }
    }

}
