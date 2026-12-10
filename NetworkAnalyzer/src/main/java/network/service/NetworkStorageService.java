package network.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import network.model.NetworkData;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class NetworkStorageService {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public void save(NetworkData data, File file) throws IOException {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            gson.toJson(data, writer);
        }
    }

    public NetworkData load(File file) throws IOException {
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            NetworkData loaded = gson.fromJson(reader, NetworkData.class);
            if (loaded == null || loaded.getNodes() == null || loaded.getLinks() == null) {
                throw new IOException("Некорректная структура JSON.");
            }
            return loaded;
        }
    }
}