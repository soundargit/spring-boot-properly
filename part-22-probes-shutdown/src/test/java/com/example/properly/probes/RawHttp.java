package com.example.properly.probes;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * One HTTP/1.1 GET over a plain socket. Unlike the JDK's HttpClient it never retries, so a request the server
 * dropped is reported as dropped: "connection refused" (nothing listening), or "closed without a response".
 */
final class RawHttp {

    static String get(int port, String path, int readTimeoutMs) {
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress("localhost", port), 500);
            s.setSoTimeout(readTimeoutMs);
            OutputStream out = s.getOutputStream();
            out.write(("GET " + path + " HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
            out.flush();
            String status = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.US_ASCII)).readLine();
            if (status == null) return "closed without a response";
            return status.split(" ")[1];
        } catch (ConnectException e) {
            return "connection refused";
        } catch (SocketTimeoutException e) {
            return "timed out";
        } catch (java.io.IOException e) {
            return "closed without a response";
        }
    }
}
