Gestione officina

Questo progetto è un'API REST fatta con Quarkus per tenere traccia dei veicoli che entrano in un'officina. C'è anche una pagina web semplice per usarla senza dover scrivere richieste a mano.

## Cosa si può fare

- Registrare un veicolo appena arrivato in officina
- Cambiare lo stato di lavorazione di un veicolo
- Vedere quali veicoli sono in officina oggi, o in un giorno a scelta
- Guardare lo storico di un veicolo, cioè tutte le volte che è venuto in officina
- Scaricare in Excel l'elenco dei veicoli presenti oggi

Uno stato può essere: `ARRIVATO`, `ACCETTATO`, `IN_LAVORAZIONE`, `PRONTO` o `RITIRATO`. Quando un veicolo passa a "in lavorazione", "pronto" o "ritirato", l'applicazione salva da sola la data di inizio lavorazione, di fine lavorazione e di ritiro.

## Cosa serve per farlo partire

- Java 21
- PostgreSQL acceso sul computer (porta 5432)
- IntelliJ, e un programma come DataGrip per lavorare sul database

## Come preparare il database

1. Crea un database che si chiami `officina`:
   ```sql
   CREATE DATABASE officina;
   ```
2. Apri il database e lancia lo script `sql/schema.sql`, che crea le tre tabelle: `proprietario`, `veicolo` e `ingresso`.
3. Se vuoi dei dati già pronti per provare, lancia **una volta sola** lo script `sql/dati_prova_veicoli.sql`: aggiunge 15 veicoli con stati e date diversi.
4. Apri `src/main/resources/application.properties` e controlla che utente e password siano quelli del tuo PostgreSQL:
   ```properties
   quarkus.datasource.db-kind=postgresql
   quarkus.datasource.username=postgres
   quarkus.datasource.password=la-tua-password
   quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/officina
   quarkus.hibernate-orm.schema-management.strategy=validate
   ```

## Come avviarlo

Da IntelliJ basta premere il pulsante verde **Run**. Se preferisci il terminale, nella cartella del progetto:

```powershell
.\mvnw quarkus:dev
```

Quando nel log compare `Listening on: http://localhost:8080` è pronto. Apri http://localhost:8080 nel browser e trovi la pagina.

## Come è organizzato il codice

Il codice è diviso in tre parti, ognuna con un compito preciso:

- **web**: riceve le richieste e risponde (`VeicoloResource`, `IngressoResource`)
- **service**: contiene la logica, per esempio i controlli sui dati e l'aggiornamento delle date (`IngressoService`, `ExcelExportService`)
- **persistence**: parla con il database, con le classi delle tabelle (`entity`) e le query (`repository`)

Una richiesta fa sempre lo stesso giro: arriva alla parte web, passa dal service e poi arriva al database.

Il frontend (`index.html`, `style.css`, `app.js`) è in `src/main/resources/META-INF/resources`, e gli script del database sono nella cartella `sql`.

## Come sono fatte le tabelle

- **proprietario**: nome, cognome, telefono, email
- **veicolo**: targa, marca, modello e il suo proprietario
- **ingresso**: ogni volta che un veicolo entra in officina se ne crea uno nuovo, con data di ingresso, stato e le date di lavorazione e ritiro

Visto che ogni visita è un ingresso a sé, lo storico di un veicolo non è altro che l'elenco dei suoi ingressi.

## Le richieste dell'API

| Cosa fa | Metodo | Indirizzo |
|---|---|---|
| Registra un nuovo veicolo | `POST` | `/veicoli` |
| Veicoli presenti oggi | `GET` | `/veicoli/presenti` |
| Veicoli presenti in un giorno | `GET` | `/veicoli/presenti?data=2026-11-10` |
| Storico di un veicolo | `GET` | `/veicoli/AB123CD/storico` |
| Excel dei veicoli presenti oggi | `GET` | `/veicoli/presenti/excel` |
| Cambia lo stato di un ingresso | `PUT` | `/ingressi/1/stato` |

**Registrare un veicolo** (`POST /veicoli`): si manda questo, e se tutto va bene la risposta è "Veicolo registrato".

```json
{
  "targa": "EF456GH",
  "marca": "Ford",
  "modello": "Fiesta",
  "nome": "Luca",
  "cognome": "Bianchi",
  "telefono": "3471234567",
  "email": "luca.bianchi@esempio.it"
}
```

Si ottiene un errore se mancano targa, nome o cognome, oppure se quel veicolo è già in officina.

**Cambiare lo stato** (`PUT /ingressi/1/stato`): il numero nell'indirizzo è l'id dell'ingresso, e nel corpo si scrive il nuovo stato.

```json
{ "stato": "IN_LAVORAZIONE" }
```

Si ottiene un errore se lo stato non esiste, se l'ingresso non viene trovato o se il veicolo è già stato ritirato.

## La pagina web

Su http://localhost:8080 si può:

- registrare un veicolo compilando il form
- vedere i veicoli in officina e cambiare lo stato dal menu a tendina
- scegliere una data per vedere chi era in officina quel giorno
- cercare lo storico di una targa
- scaricare l'Excel dei veicoli presenti oggi

## Una nota

La password del database che trovi in `application.properties` è quella che uso sul mio computer per l'esercitazione. Se provi il progetto, cambiala con la tua.