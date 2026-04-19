package info.mandarini.archivio.client.cli;

import info.mandarini.archivio.client.api.ArchivioDbClient;
import info.mandarini.archivio.client.config.ArchivioDbClientProperties;

public class ArchivioDbClientCli {

    public static void main(String[] args) {
        ArchivioDbClientProperties properties = new ArchivioDbClientProperties();
        if (args.length > 0 && !args[0].isBlank()) {
            properties.setBaseUrl(args[0]);
        }

        ArchivioDbClient client = new ArchivioDbClient(properties);
        Integer nextRow = client.getNextRowNumber();

        System.out.println("Client Archivio DB raggiungibile.");
        System.out.println("Base URL: " + properties.getBaseUrl());
        System.out.println("Prossimo numero riga: " + nextRow);
        System.out.println("Esempio ricerca: GET " + properties.getBaseUrl() + "/api/immagini?page=0&size=10");
    }
}
