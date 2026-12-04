/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file ModalitaSelezione.java
 * @brief Operazione in attesa della scelta di una riga nella tabella.
 * @version 1.0
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.controller;

/**
 * @brief Dice al controller che cosa fare quando l'impiegato sceglie una riga
 *        della tabella.
 *
 * Nei casi d'uso UC2, UC3, UC7, UC8 e UC16 l'impiegato preme prima il pulsante
 * (Modifica o Cancella) e poi sceglie la riga. Il controller ricorda il
 * pulsante premuto in un campo di questo tipo; alla scelta della riga esegue
 * l'operazione e torna a NESSUNA.
 *
 * È comune ai tre controller (DRY) e visibile solo nel package controller.
 */
enum ModalitaSelezione {
    NESSUNA, ///< Nessuna operazione in attesa: scegliere una riga la seleziona soltanto.
    MODIFICA, ///< È stato premuto Modifica: la riga scelta viene caricata nel form.
    CANCELLAZIONE ///< È stato premuto Cancella: la riga scelta viene cancellata dopo conferma.
}
