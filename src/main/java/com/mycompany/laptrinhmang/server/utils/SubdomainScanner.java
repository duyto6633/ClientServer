package com.mycompany.laptrinhmang.server.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SubdomainScanner {
    
    private static final String WORDLIST_URL = "https://raw.githubusercontent.com/danielmiessler/SecLists/master/Discovery/DNS/subdomains-top1million-110000.txt";
    private static final int MAX_THREADS = 50;
    private static final int MAX_SUBDOMAINS = 2000;
    
    public static List<String> scanSubdomains(String domain) {
        List<String> foundSubdomains = new ArrayList<>();
        List<String> wordlist = downloadWordlist();
        
        if (wordlist.isEmpty()) {
            foundSubdomains.add("Error: Could not download wordlist");
            return foundSubdomains;
        }
        
        ExecutorService executor = Executors.newFixedThreadPool(MAX_THREADS);
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        
        int count = 0;
        for (String subdomain : wordlist) {
            if (count++ > MAX_SUBDOMAINS) break;
            
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                String fullDomain = subdomain.trim() + "." + domain;
                if (isSubdomainValid(fullDomain)) {
                    synchronized (foundSubdomains) {
                        foundSubdomains.add(fullDomain);
                        System.out.println("Found: " + fullDomain);
                    }
                }
            }, executor);
            
            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();
        
        return foundSubdomains;
    }
    
    private static List<String> downloadWordlist() {
        List<String> wordlist = new ArrayList<>();
        try {
            URL url = new URL(WORDLIST_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    wordlist.add(line.trim());
                }
            }
            reader.close();
            
            System.out.println("Downloaded " + wordlist.size() + " subdomains from wordlist");
        } catch (Exception e) {
            System.err.println("Failed to download wordlist: " + e.getMessage());
            // Fallback wordlist
            wordlist.add("www");
            wordlist.add("mail");
            wordlist.add("ftp");
            wordlist.add("admin");
            wordlist.add("api");
            wordlist.add("dev");
            wordlist.add("test");
            wordlist.add("staging");
        }
        return wordlist;
    }
    
    private static boolean isSubdomainValid(String subdomain) {
        try {
            InetAddress.getByName(subdomain);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}