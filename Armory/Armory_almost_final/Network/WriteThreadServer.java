package Armory.Network;

import java.util.HashMap;
import java.util.Scanner;

import Armory.util.SocketWrapper;

public class WriteThreadServer implements Runnable {

    private Thread thr;
    String name;
    public HashMap<String, SocketWrapper> clientMap;

    public WriteThreadServer(HashMap<String, SocketWrapper> map, String name) {
        this.clientMap = map;
        this.name = name;
        this.thr = new Thread(this);
        thr.start();
    }

    public HashMap<String, SocketWrapper> getClientMap() {
        return clientMap;
    }

    public void setClientMap(HashMap<String, SocketWrapper> clientMap) {
        this.clientMap = clientMap;
    }

    public void run() {
        Scanner input = null;
        try {
            input = new Scanner(System.in);
            while (true) {
                String[] s = input.nextLine().split(",",2);
                if (s.length < 2)
                    continue;

                    String targetClient = s[0].trim();
                    String message = s[1].trim();
                SocketWrapper socketWrapper = clientMap.get(targetClient);
                if (socketWrapper != null) {
                    socketWrapper.write("owner:" + message);
                    System.out.println("Sent message to " + targetClient + ": " + message);
                } else {
                    System.out.println("Client not found: " + targetClient);
                }
            }
        } catch (Exception e) {
            System.out.println("WriteThreadServer error: " + e);
        } finally {
            if (input != null)
                input.close();
        }
    }
}