# Prenotazione Aule

Progetto del corso di Ingegneria del Software, Università degli Studi di Salerno, A.A. 2026/2027.

Applicazione desktop JavaFX per gestire le aule, i docenti e le prenotazioni delle attività didattiche.

## Funzionalità

- **Aule** — inserimento, modifica, cancellazione e ricerca per nome, codice o capienza minima.
- **Docenti** — inserimento, modifica, cancellazione e ricerca per cognome o e-mail.
- **Prenotazioni** — la schermata è presente e il controller è in lavorazione. Il modello gestisce le prenotazioni singole e settimanali e verifica le sovrapposizioni per aula e docente.

## Requisiti

- Oracle JDK 8u441 con JavaFX 8
- Apache Maven

## Avvio

Aprire un terminale nella cartella che contiene `pom.xml`. Controllare che Maven usi Java 8 con `mvn -version`, quindi eseguire:

```bash
mvn compile exec:java
```

In NetBeans, aprire la cartella come progetto Maven. La classe di avvio è `it.unisa.diem.ids.controller.Main`.

Per generare ed eseguire il JAR, usare:

```bash
mvn package
java -jar target/ids-1.0.jar
```

## Archivio locale

L'applicazione usa il file `archivio.txt` nella cartella da cui viene avviata. Al primo avvio, se il file è assente, l'archivio parte vuoto. Il file viene creato al primo salvataggio e contiene i dati in formato testo UTF-8.

## Struttura del progetto

Il progetto segue il pattern MVC. Il codice Java si trova in `src/main/java` e le viste FXML in `src/main/resources`.

| Package | Responsabilità |
| --- | --- |
| `model` | Entità, archivi in memoria e regole di gestione delle prenotazioni |
| `view` | Dialoghi dell'interfaccia e viste FXML nelle risorse |
| `controller` | Avvio dell'applicazione e gestione delle interazioni con le viste |
| `persistenza` | Lettura e scrittura dell'archivio locale |

## Test

I test automatici usano JUnit 4 e si trovano in `src/test/java`. Per eseguirli:

```bash
mvn test
```

## Documentazione

- [Specifica dei requisiti, versione 1.1](Requirements%20Engineering/Requirements%20Engineering%20v1.1.pdf)
- [Documento di progettazione, versione 2.2](Documentazione%20di%20design/Documento_di_Progettazione_Prenotazione_aule_v2.2.pdf)

Con Doxygen installato, eseguire `doxygen Doxyfile` dalla radice del progetto e aprire `html/index.html`.

## Gruppo

- Pietro Iovaro - matricola: 0612710380
- Greta Matarazzo - matricola: 0612710651
- Rosa Leporace - matricola: 0612710371
- Raffaele Tucci - matricola: 0612711151