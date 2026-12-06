package pawpal;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MongoServis {
    private static final String CONNECTION_STRING = "mongodb+srv://irmacekric7_db_user:KF9FgfTY2FhSyPkm@irmacc.rfm2equ.mongodb.net";
    private static final String NAZIV_BAZE = "pawpal";
    private static final String NAZIV_KOLEKCIJE = "psi";

    private final MongoClient client;
    private final MongoCollection<Document> kolekcija;

    public MongoServis() {
        this.client = MongoClients.create(CONNECTION_STRING);
        MongoDatabase baza = client.getDatabase(NAZIV_BAZE);
        this.kolekcija = baza.getCollection(NAZIV_KOLEKCIJE);
        ubaciPocetnePodatkeAkoJePrazno();
    }

    private void ubaciPocetnePodatkeAkoJePrazno() {
        if (kolekcija.countDocuments() == 0) {
            List<Document> pocetniPsi = Arrays.asList(
                    new Document("ime", "Rex")
                            .append("dob", 3)
                            .append("pasmina", "Mješanac")
                            .append("status", "U skloništu")
                            .append("velicina", "Srednji"),
                    new Document("ime", "Luna")
                            .append("dob", 2)
                            .append("pasmina", "Labrador")
                            .append("status", "U skloništu")
                            .append("velicina", "Veliki"),
                    new Document("ime", "Boris")
                            .append("dob", 7)
                            .append("pasmina", "Mješanac")
                            .append("status", "U skloništu")
                            .append("velicina", "Veliki"),
                    new Document("ime", "Zara")
                            .append("dob", 1)
                            .append("pasmina", "Husky")
                            .append("status", "U skloništu")
                            .append("velicina", "Srednji")
            );
            kolekcija.insertMany(pocetniPsi);
        }
    }

    public List<Pas> dohvatiSvePse() {
        List<Pas> lista = new ArrayList<>();
        for (Document doc : kolekcija.find()) {
            Pas pas = new Pas(
                    doc.getObjectId("_id") != null ? doc.getObjectId("_id").toHexString() : "",
                    doc.getString("ime"),
                    doc.getInteger("dob", 0),
                    doc.getString("pasmina"),
                    doc.getString("status"),
                    doc.getString("velicina")
            );
            lista.add(pas);
        }
        return lista;
    }

    public void upisiPsa(Pas pas) {
        Document doc = new Document("ime", pas.getIme())
                .append("dob", pas.getDob())
                .append("pasmina", pas.getPasmina())
                .append("status", pas.getStatus())
                .append("velicina", pas.getVelicina());
        kolekcija.insertOne(doc);
    }

    public void azurirajPsa(Pas pas) {
        if (pas.getId() == null || pas.getId().isEmpty()) {
            return;
        }
        kolekcija.updateOne(
                Filters.eq("_id", new ObjectId(pas.getId())),
                Updates.combine(
                        Updates.set("ime", pas.getIme()),
                        Updates.set("dob", pas.getDob()),
                        Updates.set("pasmina", pas.getPasmina()),
                        Updates.set("status", pas.getStatus()),
                        Updates.set("velicina", pas.getVelicina())
                )
        );
    }

    public void obrisiPsa(String id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        kolekcija.deleteOne(Filters.eq("_id", new ObjectId(id)));
    }

    public void udomiPsa(String id) {
        if (id == null || id.isEmpty()) {
            return;
        }
        kolekcija.updateOne(
                Filters.eq("_id", new ObjectId(id)),
                Updates.set("status", "Udomljen")
        );
    }

    public void zatvori() {
        if (client != null) {
            client.close();
        }
    }
}