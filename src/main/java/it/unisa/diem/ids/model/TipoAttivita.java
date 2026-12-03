/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file TipoAttivita.java
 * @brief Tipologie di attività ammesse per una prenotazione.
 * @version 1.0
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.model;

/**
 * @brief Elenco chiuso dei tipi di attività di una prenotazione (requisito ED3.3).
 *
 * È un enum e non una classe perché i valori sono fissi e non hanno
 * comportamento proprio.
 */
public enum TipoAttivita {
    
    LEZIONE, ///< Lezione di un corso.
    ESAME, ///< Prova d'esame.
    SEMINARIO, ///<Seminario.
    ALTRO ///< Qualunque altra attività.
}
