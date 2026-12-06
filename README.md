1. Uvod i cilj projekta
   Cilj Projekta 1 bio je nadogradnja laboratorijske vježbe PawPal Sklonište u cjelovitu
   desktop aplikaciju pod nazivom PawPal Kartoteka s grafičkim korisničkim sučeljem
   (GUI) i trajnom pohranom podataka. U početnoj verziji evidencija pasa čuvala se
   isključivo u radnoj memoriji programa, što je značilo da se zatvaranjem aplikacije svi
   uneseni podaci gube. Kroz ovaj projekat omogućeno je da se svaki pas čuva kao zaseban dokument u
   lokalnoj MongoDB bazi podataka, uz potpunu podršku za pregled, unos, ažuriranje, brisanje, udomljavanje pasa i generisanje tekstualnog izvještaja. 2. Arhitektura sistema
   Aplikacija je razvijena u programskom jeziku java (IntelliJ IDEA) unutar paketa
   pawpal i podijeljena je u četiri logičke cjeline po principu razdvajanja modela
   podataka, sloja za rad s bazom i korisničkog sučelja:  Pas.java (Model podataka): Predstavlja entitet psa u skloništu i sadrži atribute id, ime, dob, pasmina, status i velicina, zajedno s konstruktorima, getterima i setterima.  MongoServis.java (Pristup bazi podataka): Odgovoran je za uspostavljanje veze sa
   lokalnim MongoDB serverom, inicijalizaciju početnih zapisa ako je kolekcija prazna, te izvršavanje svih CRUD operacija (dohvat svih pasa, upis, ažuriranje po ID-u, brisanje i promjena statusa pri udomljavanju).  GlavniProzor.java (Grafičko korisničko sučelje): Klasa nasljeđuje JFrame i
   implementira kompletan korisnički interfejs pomoću biblioteke Java Swing, obradu
   događaja i izvoz izvještaja u TXT datoteku.  Main.java (Ulazna tačka aplikacije): Pokreće grafičko sučelje unutar Swing Event
   Dispatch Thread-a.
3. Odabrani tehnički pristupi
   Prilikom izrade aplikacije odabrana su sljedeća tehnička rješenja:  NoSQL pohrana putem lokalnog MongoDB servera: Svaki karton psa pohranjuje
   se kao JSON/BSON dokument u kolekciji. Prilikom prvog pokretanja aplikacije
   automatski se provjerava stanje kolekcije i ubacuju četiri početna psa iz vježbe (Rex, Luna, Boris i Zara), čime je osigurano da baza odmah sadrži validne početne podatke.  Java Swing i DefaultTableModel: Za prikaz svih pasa korištena je komponenta
   JTable sa onemogućenim direktnim uređivanjem ćelija u tabeli, kako bi se sve
   izmjene vršile kontrolisano kroz formu i validaciju unosa. Odabirom reda u tabeli
   automatski se učitavaju podaci odabranog psa u polja forme.  Validacija korisničkog unosa i dijalog potvrde: Prije svakog upisa ili ažuriranja
   provjerava se da polja za ime i pasminu nisu prazna te da je dob pozitivan cijeli broj. Za kritične akcije (brisanje kartona i udomljavanje) uvedeni su dijaloški prozori
   (JOptionPane.showConfirmDialog) kako bi se spriječile slučajne izmjene u bazi.  Očuvanje historije pri udomljavanju: Umjesto brisanja zapisa iz kolekcije, akcija
   udomljavanja ažurira polje status na vrijednost "Udomljen" po jedinstvenom
   identifikatoru dokumenta, čime evidencija o psu ostaje trajno sačuvana. 4. Ključne funkcionalnosti aplikacije
   4.1. Prikaz tabele i upis novog psa
   Na centralnom dijelu prozora nalazi se tabela sa kolonama ID, Ime, Dob, Pasmina, Status i Veličina koja prikazuje sve pse iz MongoDB baze. Ispod tabele smještena je
   forma za unos podataka s tekstualnim poljima i dva padajuća popisa:  Status: U skloništu, Na liječenju, Udomljen
    Veličina: Mali, Srednji, Veliki
   Klikom na dugme „Upiši psa“ kreira se novi dokument u MongoDB kolekciji, tabela
   se automatski osvježava i polja forme se čiste za sljedeći unos.
   4.2. Ažuriranje kartona psa
   Klikom na bilo koji red u tabeli podaci odabranog psa učitavaju se u polja forme
   ispod tabele, a njegov ID se pamti u aplikaciji. Nakon izmjene imena, dobi, pasmine, statusa ili veličine, klikom na dugme „Ažuriraj“ mijenja se postojeći dokument u
   MongoDB bazi putem njegovog jedinstvenog ID-a i tabela se odmah osvježava.
   4.3. Brisanje kartona i udomljavanje psa
    Brisanje: Namijenjeno je uklanjanju pogrešno upisanih zapisa. Nakon odabira reda i
   klika na dugme „Briši“, prikazuje se dijaloški prozor s pitanjem: „Jeste li sigurni da
   želite izbrisati ovaj karton?“. Tek nakon potvrde korisnika zapis se trajno uklanja iz
   baze i tabela se osvježava.
    Udomljavanje: Nakon odabira psa iz tabele i potvrde u dijaloškom prozoru, status
   psa se mijenja u Udomljen, dok dokument ostaje pohranjen u bazi podataka radi
   očuvanja kompletne evidencije skloništa.
   4.4. Export izvještaja u TXT datoteku
   Klikom na dugme „Export“ aplikacija dohvaća trenutno stanje svih pasa iz baze, računa zbirnu statistiku po statusima i veličinama te zapisuje čitljiv izvještaj u
   datoteku pawpal_izvjestaj.txt. Izvještaj sadrži ukupan broj pasa, broj pasa u skloništu, udomljenih i na liječenju, raspodjelu po veličini (Mali, Srednji, Veliki) te detaljan
   spisak svih kartona.
5. Zaključak
   Realizacijom projekta PawPal Kartoteka uspješno je riješen problem gubitka podataka
   povezivanjem Java Swing aplikacije sa lokalnom MongoDB bazom podataka. Aplikacija omogućava jednostavan i pregledan rad s kartonima pasa, kontrolisan unos
   putem padajućih popisa i validacija, očuvanje historije udomljenih pasa te brz izvoz
   statističkog izvještaja u tekstualnu datoteku.