package com.vehicularcloud.network;

import com.vehicularcloud.model.OwnerInput;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class VehicleOwnerClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 6000;
    private static final int READ_TIMEOUT_MS = 8000;

    public String sendOwnerToServer(OwnerInput owner) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT)) {
            // avoid waiting forever
            socket.setSoTimeout(READ_TIMEOUT_MS);

            try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream()))) {

                // build request line
                String request = String.format(
                        "VEHICLE_OWNER,%s,%s,%s,%d,%s,%.2f",
                        owner.ownerId(),
                        owner.vehicleMake(),
                        owner.vehicleModel(),
                        owner.vehicleYear(),
                        owner.licensePlate(),
                        owner.residencyHours()
                );

                // send request
                out.println(request);
                System.out.println("Sent to server: " + request);

                // read ack
                String ack = in.readLine();
                if (ack == null) {
                    return "Error: No acknowledgment received from VC Controller.";
                }
                System.out.println("Server ACK: " + ack);

                // read final decision
                String decision = in.readLine();
                if (decision == null) {
                    return "Error: No final decision received from VC Controller.";
                }

                decision = decision.trim();
                System.out.println("Server decision: " + decision);

                return decision; // expected: ACCEPTED or REJECTED
            }

        } catch (SocketTimeoutException e) {
            e.printStackTrace();
            return "Error: Timed out waiting for VC Controller response.";
        } catch (IOException e) {
            e.printStackTrace();
            return "Error: Could not connect to VC Controller server.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: Unexpected error while talking to VC Controller.";
        }
    }
}
