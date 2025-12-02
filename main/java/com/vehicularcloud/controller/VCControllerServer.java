package com.vehicularcloud.controller;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

import com.vehicularcloud.gui.VCControllerGUI;
import com.vehicularcloud.storage.ServerStorageAdapter;

/**
 * Member 3: Sadia Sultana
 * Milestone 5 – VC Controller Server
 *
 * This server waits for Task Owner and Vehicle Owner clients.
 * It:
 *  - Reads their requests
 *  - Sends ACK
 *  - Shows request in GUI
 *  - Waits for Accept/Reject
 *  - Sends final result back to the client
 */

public class VCControllerServer {

    public static final int PORT = 6000;

    // Starts the server and the GUI
    public static void main(String[] args) {

        // Start GUI on separate thread
        javax.swing.SwingUtilities.invokeLater(VCControllerGUI::createAndShowGUI);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {

            System.out.println("VC Controller Server running on port " + PORT + "...");

            while (true) {
                // Accept client
                Socket clientSocket = serverSocket.accept();
                System.out.println("Connected: " + clientSocket.getInetAddress());

                // Handle client in new thread
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// Handles ONE client request at a time
class ClientHandler implements Runnable {

    private final Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {

            String request = reader.readLine(); // read request

            if (request == null) {
                socket.close();
                return;
            }

            System.out.println("Received: " + request);

            // Step 1 — Send ACK
            writer.println("ACK: Request received");

            // Step 2 — Identify request type
            RequestType type;

            if (request.startsWith("TASK_OWNER")) {
                type = RequestType.TASK_OWNER;
            } else if (request.startsWith("VEHICLE_OWNER")) {
                type = RequestType.VEHICLE_OWNER;
            } else {
                writer.println("REJECTED (Invalid Request)");
                socket.close();
                return;
            }

            // Step 3 — Wait for Accept/Reject from GUI
            boolean accepted = VCControllerGUI.waitForDecision(type, request);

            // Step 4 — Respond to client
            if (accepted) {
                writer.println("ACCEPTED");
                ServerStorageAdapter.saveData(type, request); // Member 4
            } else {
                writer.println("REJECTED");
            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
