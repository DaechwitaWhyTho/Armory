package Armory.Network;

import java.io.IOException;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import Armory.Order;
import Armory.util.SocketWrapper;

public class WriteThreadClient implements Runnable {

    private Thread thr;
    private SocketWrapper socketWrapper;
    private String name;
    private BlockingQueue<Object> sendQueue = new LinkedBlockingQueue<>();

    public WriteThreadClient(SocketWrapper socketWrapper, String name) {
        this.socketWrapper = socketWrapper;
        this.name = name;
        this.thr = new Thread(this);
        thr.start();
    }

    public void sendObject(Object obj) {
        sendQueue.offer(obj);
    }

    public void run() {
        try {
            while (true) {
                Object obj = sendQueue.take();
                socketWrapper.write(obj);
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            try {
                socketWrapper.closeConnection();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
