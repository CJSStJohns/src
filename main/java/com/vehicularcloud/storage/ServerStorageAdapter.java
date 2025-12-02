package com.vehicularcloud.storage;

import com.vehicularcloud.controller.RequestType;
import com.vehicularcloud.model.ClientInput;
import com.vehicularcloud.model.OwnerInput;
import com.vehicularcloud.validation.InputValidator;
import java.time.LocalDateTime;

/**
 * Adapter class that bridges the VC Controller Server with the storage system.
 * Parses incoming request strings and saves them to CSV via the repository.
 *
 * Member 4: Rezwan - Integration & Storage
 * Milestone 5
 */
public class ServerStorageAdapter {

    private static final CSVStorageManager csvManager = new CSVStorageManager();
    private static final CSVTransactionRepository repository = new CSVTransactionRepository(csvManager);

    /**
     * Parses and saves data from the VC Controller server.
     *
     * @param type The type of request (TASK_OWNER or VEHICLE_OWNER)
     * @param request The comma-separated request string
     */
    public static void saveData(RequestType type, String request) {
        try {
            String[] parts = request.split(",");

            if (type == RequestType.VEHICLE_OWNER) {
                // Parse: VEHICLE_OWNER,ownerId,make,model,year,plate,residency
                if (parts.length != 7) {
                    System.err.println("Invalid VEHICLE_OWNER request format. Expected 7 parts, got " + parts.length);
                    return;
                }

                String ownerId = parts[1].trim();
                String make = parts[2].trim();
                String model = parts[3].trim();
                int year = Integer.parseInt(parts[4].trim());
                String plate = parts[5].trim();
                double residency = Double.parseDouble(parts[6].trim());

                OwnerInput owner = new OwnerInput(ownerId, make, model, year, plate, residency);
                repository.saveOwner(owner);
                System.out.println("✓ Saved vehicle owner: " + ownerId);

            } else if (type == RequestType.TASK_OWNER) {
                // Parse: TASK_OWNER,clientId,jobName,duration,deadline
                if (parts.length != 5) {
                    System.err.println("Invalid TASK_OWNER request format. Expected 5 parts, got " + parts.length);
                    return;
                }

                String clientId = parts[1].trim();
                String jobName = parts[2].trim();
                double duration = Double.parseDouble(parts[3].trim());
                String deadlineStr = parts[4].trim();

                // Parse deadline using the same format as InputValidator
                LocalDateTime deadline = LocalDateTime.parse(deadlineStr, InputValidator.DEADLINE_FMT);

                ClientInput client = new ClientInput(clientId, jobName, duration, deadline);
                repository.saveClient(client);

                // Also save to jobs.csv for completion time calculation
                saveJobToCSV(clientId, jobName, duration);

                System.out.println("✓ Saved task owner: " + clientId + " (job: " + jobName + ")");
            }

        } catch (NumberFormatException e) {
            System.err.println("Error parsing numeric values: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error saving data from request: " + request);
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Helper method to save job data to jobs.csv
     */
    private static void saveJobToCSV(String clientId, String jobName, double durationHours) {
        try {
            JobStorageManager jobStorage = new JobStorageManager();

            // Convert client ID to job ID (parse as int or use hashCode)
            int jobID;
            try {
                jobID = Integer.parseInt(clientId);
            } catch (NumberFormatException e) {
                // If client ID is not a number, use hashCode as job ID
                jobID = clientId.hashCode() & Integer.MAX_VALUE; // Ensure positive
            }

            // Convert hours to seconds
            int durationSeconds = (int) (durationHours * 3600);

            jobStorage.saveJob(jobID, jobName, durationSeconds);
            System.out.println("✓ Saved job to jobs.csv: ID=" + jobID + ", duration=" + durationSeconds + "s");

        } catch (Exception e) {
            System.err.println("Error saving job to jobs.csv: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
