package ci553.happyshop.storageAccess;

import ci553.happyshop.orderManagement.OrderState;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// This class manages creation, updating, and relocation of order files
// It is used by OrderHub to manage file-based representation of orders
// Each order is stored as a text file in a state-specific folder (ordered, progressing, collected)
// Exception handling follows the same approach as DerbyRW
public class OrderFileManager {

    // This method creates a new order file in the specified directory with the given content
    public static void createOrderFile(Path dir, int orderId, String orderDetail) {
        String orderFileName = orderId +".txt";
        Path path = dir.resolve(orderFileName); // eg. orders/ordered/12.txt
        if(Files.notExists(path)) {
            try{
                Files.createFile(path);
                try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                    writer.write(orderDetail);
                    writer.newLine();
                    System.out.println(path + " created");
                }
            } catch (IOException e) {
                System.out.println("Create order file failed");
            }
        } else{
            System.out.println(path + " already exists");
        }
    }

    // Updates the order's state and corresponding timestamp, then moves the order file to the new state folder.
    // Ordered state in orders/ordered
    // Progressing state in orders/progressing
    // Collected state in orders/collected
    public static boolean updateAndMoveOrderFile(int orderId, OrderState newState, Path sourceDir, Path targetDir)  {
        String orderFileName = orderId +".txt";
        Path sourcePath = sourceDir.resolve(orderFileName);
        Path targetPath = targetDir.resolve(orderFileName);
        if (Files.exists(sourcePath)) {
            try{
                updateOrderStateAndTime(sourceDir,orderId,newState); // Edit the file to update order state and add time
                if(!sourceDir.equals(targetDir)) // Move the file only if the source and destination are different
                    Files.move(sourcePath,targetPath);
                return true;
            } catch (IOException e) {
                System.out.println(sourcePath + " update failed");
                return false;
            }
        } else{
            System.out.println(sourcePath + " not found");
            return false;
        }
    }

    // This method updates the order's state and corresponding timestamp in the order file
    private static void updateOrderStateAndTime(Path sourceDir, int orderId, OrderState newState) throws IOException {
        String orderFileName = orderId +".txt";
        String tempFileName = orderId + "_temp.txt";
        Path sourcePath = sourceDir.resolve(orderFileName);
        Path tempFilePath = sourceDir.resolve(tempFileName);

        try (BufferedReader reader = Files.newBufferedReader(sourcePath, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(tempFilePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("State")) {
                    line = "State: " + newState;
                } else if (newState.equals(OrderState.PROGRESSING) && line.startsWith("ProgressingDateTime")) {
                    line = "ProgressingDateTime: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } else if (newState.equals(OrderState.COLLECTED) && line.startsWith("CollectedDateTime")) {
                    line = "CollectedDateTime: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                }
                writer.write(line);
                writer.newLine();
            }
        }

        // Replace the original file with the updated temp file
        try {
            Files.move(tempFilePath, sourcePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Move failed: " + e.getMessage());
            Files.deleteIfExists(tempFilePath); // Delete temp file ONLY IF move failed and it still exists
        }
    }

    // Reads the content of an order file as a single string
    public static String readOrderFile(Path dir, int orderId) {
        String orderFileName = orderId +".txt";
        Path path = dir.resolve(orderFileName);

        // Check if the file exists before reading
        if (Files.exists(path)) {
            try {
                return String.join("\n", Files.readAllLines(path));
            } catch (IOException e) {
                System.out.println("Read file failed: " + path);
                return null;
            }
        } else{
            System.out.println("Order file not found: " + path);
            return null;
        }
    }

}
