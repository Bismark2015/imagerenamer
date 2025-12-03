package imagerenamer;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

public class ConsoleCarpetRenamer {
    
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     CARPET IMAGE RENAMER - ECLIPSE   ║");
        System.out.println("╚══════════════════════════════════════╝\n");
        
        Scanner scanner = new Scanner(System.in);
        
        // Path to your folder
        String defaultPath = "C:/Users/ADWEN PA/Desktop/new design";
        System.out.println("Looking for folder:");
        System.out.println("  " + defaultPath + "\n");
        
        File folder = new File(defaultPath);
        
        if (!folder.exists()) {
            System.out.println("❌ Folder not found at default location!");
            System.out.print("Enter full path to your 'new design' folder: ");
            String customPath = scanner.nextLine().trim();
            
            if (customPath.isEmpty()) {
                customPath = defaultPath;
            }
            
            folder = new File(customPath);
            if (!folder.exists()) {
                System.out.println("Folder still not found. Exiting.");
                scanner.close();
                return;
            }
        }
        
        System.out.println("✅ Found folder: " + folder.getAbsolutePath() + "\n");
        
        // Get all image files
        File[] imageFiles = getImageFiles(folder);
        
        if (imageFiles.length == 0) {
            System.out.println("No image files found in the folder!");
            System.out.println("Supported formats: .jpg .jpeg .png .gif .bmp .webp");
            scanner.close();
            return;
        }
        
        System.out.println("📸 Found " + imageFiles.length + " image files:\n");
        
        for (int i = 0; i < imageFiles.length; i++) {
            System.out.printf("  %2d. %s\n", i+1, cleanFileName(imageFiles[i].getName())); // CHANGED HERE
        }
        
        // Get starting number
        System.out.print("\n🔢 Start numbering from (default 1): ");
        String startInput = scanner.nextLine().trim();
        int startNumber = 1;
        
        if (!startInput.isEmpty()) {
            try {
                startNumber = Integer.parseInt(startInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Using 1.");
            }
        }
        
        // Show preview
        System.out.println("\n📋 PREVIEW OF NEW NAMES:");
        System.out.println("══════════════════════════════════");
        for (int i = 0; i < imageFiles.length; i++) {
            String ext = getExtension(imageFiles[i].getName());
            System.out.printf("  carpet_%2d%s\n", startNumber + i, ext);
        }
        System.out.println("══════════════════════════════════\n");
        
        // Confirm
        System.out.print("✅ Proceed with renaming? (y/n): ");
        String confirm = scanner.nextLine().toLowerCase();
        
        if (!confirm.equals("y") && !confirm.equals("yes")) {
            System.out.println("Renaming cancelled.");
            scanner.close();
            return;
        }
        
        scanner.close();
        
        // Rename files
        System.out.println("\n🔄 Renaming in progress...\n");
        int renamedCount = 0;
        
        for (int i = 0; i < imageFiles.length; i++) {
            File originalFile = imageFiles[i];
            String extension = getExtension(originalFile.getName());
            String newName = "carpet_" + (startNumber + i) + extension;
            File newFile = new File(folder, newName);
            
            // Check for duplicates
            int copyNum = 1;
            while (newFile.exists()) {
                newName = "kofi" + (startNumber + i) + "_" + copyNum + extension;
                newFile = new File(folder, newName);
                copyNum++;
            }
            
            if (originalFile.renameTo(newFile)) {
                System.out.printf("✓ %-40s → %s\n", 
                    cleanFileName(originalFile.getName()), newName); // CHANGED HERE
                renamedCount++;
            } else {
                System.out.printf("✗ Failed: %s\n", cleanFileName(originalFile.getName())); // CHANGED HERE
            }
        }
        
        // Completion message
        System.out.println("\n" + "═".repeat(50));
        System.out.println("🎉 RENAMING COMPLETE!");
        System.out.println("═".repeat(50));
        System.out.println("Successfully renamed: " + renamedCount + " files");
        System.out.println("Location: " + folder.getAbsolutePath());
        System.out.println("\nYour images are now named:");
        System.out.println("  carpet_" + startNumber + ".*");
        System.out.println("  carpet_" + (startNumber + 1) + ".*");
        System.out.println("  ...");
        System.out.println("  carpet_" + (startNumber + renamedCount - 1) + ".*");
        System.out.println("\nPress Enter in Eclipse Console to exit...");
        
        try {
            System.in.read();
        } catch (Exception e) {}
    }
    
    private static File[] getImageFiles(File folder) {
        File[] allFiles = folder.listFiles();
        if (allFiles == null) return new File[0];
        
        return Arrays.stream(allFiles)
            .filter(File::isFile)
            .filter(f -> {
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || 
                       name.endsWith(".png") || name.endsWith(".gif") || 
                       name.endsWith(".bmp") || name.endsWith(".webp");
            })
            .sorted(Comparator.comparing(File::getName))
            .toArray(File[]::new);
    }
    
    private static String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex > 0 ? filename.substring(dotIndex) : ".jpg";
    }
    
    // ADD THIS METHOD - Date cleaner
    private static String cleanFileName(String filename) {
        // Remove common date patterns
        String cleaned = filename
            .replaceAll("_\\d{4}-\\d{2}-\\d{2}", "")  // _2024-01-15
            .replaceAll("_\\d{8}", "")                // _20240115
            .replaceAll("\\s\\d{4}-\\d{2}-\\d{2}", "") // space 2024-01-15
            .replaceAll("\\d{4}-\\d{2}-\\d{2}", "")   // 2024-01-15
            .replaceAll("\\d{8}", "")                 // 20240115
            .trim();
        
        return cleaned.isEmpty() ? filename : cleaned;
    }
}