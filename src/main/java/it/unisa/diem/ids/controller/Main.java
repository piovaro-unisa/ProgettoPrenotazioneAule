package it.unisa.diem.ids.controller;
import it.unisa.diem.ids.model.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
            ElencoAule a = new ElencoAule(); 
            Aula A1 = new Aula("A1", "nome", "E", 2, 100);
            Aula A2 = new Aula("A2", "labella", "E", 1, 150);
            Aula A10 = new Aula ("A10", "bla", "F", 2, 100);
            
            a.aggiungi(A10);
            a.aggiungi(A2);
            a.aggiungi(A1);
            
            List<Aula> auleList = new ArrayList<>();
            auleList = a.getTutte();
            
            for (Aula b : auleList){
                System.out.println();
            }
        }
    }
