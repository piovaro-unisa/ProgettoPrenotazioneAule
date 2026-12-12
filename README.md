# Prenotazione Aule

Progetto di Ingegneria del Software, Università degli Studi di Salerno, A.A. 2026/2027.

L'applicazione JavaFX gestisce aule e docenti, cerca le aule disponibili e registra prenotazioni singole o settimanali. Verifica le sovrapposizioni sia per aula sia per docente. Permette di filtrare l'elenco delle prenotazioni e cancellare una singola occorrenza oppure le occorrenze future a partire da quella selezionata.

## Avvio rapido

Estrarre lo ZIP in una cartella separata per conservare eventuali archivi di lavoro. Aprire PowerShell nella cartella `PrenotazioneAule` che contiene `pom.xml` e `archivio.txt`. Con `JAVA_HOME` impostato su Oracle JDK 8 con JavaFX 8, eseguire il JAR incluso.

```powershell (Windows)
& "$env:JAVA_HOME\bin\java.exe" -jar .\target\ids-1.1.jar
```

Per ricompilare da sorgente ed eseguire tutti i test, verificare che Maven usi Java 8. La versione verificata è Oracle JDK 8u441 con Maven 3.9.16.

```powershell (Windows)
mvn -version
mvn clean verify
```

È anche possibile avviare con `mvn compile exec:java` o aprire il progetto Maven in NetBeans. La classe principale è `it.unisa.diem.ids.controller.Main`.

## Archivio locale

La cartella di avvio deve essere scrivibile. Il file `archivio.txt` incluso contiene 30 aule, 24 docenti e 74 prenotazioni. Per iniziare da zero, avviare l'applicazione da una cartella senza archivio. Il primo salvataggio crea il file.

Il programma consente più avvii. Usare una sola finestra per volta sullo stesso archivio. Ogni sessione carica una copia dei dati e chi salva per ultimo può sovrascrivere il lavoro delle altre. Il requisito NF4 della SRS originale rimane da discutere.

Ogni salvataggio riscrive direttamente il file in UTF-8. Un'interruzione durante la scrittura può lasciare il file incompleto. Per dati importanti, conservare una copia separata ad applicazione chiusa.

## Struttura MVC

| Package | Responsabilità |
| --- | --- |
| `model` | Entità, validazione, elenchi e regole delle prenotazioni |
| `view` | Dialoghi e viste FXML in `src/main/resources` |
| `controller` | Avvio e gestione delle interazioni con le viste |
| `persistenza` | Lettura e scrittura del formato testuale |

## Test e documentazione

- [Proposta di specifica dei requisiti 1.2](Requirements%20Engineering/Requirements_Engineering_v1.2.pdf).
- [Documento di progettazione 2.4](Documentazione%20di%20design/Documento_di_Progettazione_Prenotazione_aule_v2.4.pdf).

Per generare la documentazione delle interfacce pubbliche eseguire `doxygen Doxyfile` dalla radice del progetto e aprire `html/index.html`.

## Gruppo

- Pietro Iovaro - matricola: 0612710380
- Greta Matarazzo - matricola: 0612710651
- Rosa Leporace - matricola: 0612710371
- Raffaele Tucci - matricola: 0612711151
