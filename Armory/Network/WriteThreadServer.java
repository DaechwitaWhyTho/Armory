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
                String[] s = input.nextLine().split(",");
                if (s.length < 2)
                    continue;

                SocketWrapper socketWrapper = clientMap.get(s[0]);
                if (socketWrapper != null) {
                    socketWrapper.write(name + ":" + s[1]);
                } else {
                    System.out.println("Client not found: " + s[0]);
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