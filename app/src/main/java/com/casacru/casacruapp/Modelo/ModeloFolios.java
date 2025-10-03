package com.casacru.casacruapp.Modelo;

public class ModeloFolios {
    private int Id;
    private String Folio;
    private String Almacen;

    public ModeloFolios(int id, String folio, String almacen) {
        Id=id;
        Folio = folio;
        Almacen = almacen;
    }

    public int getId() {
        return Id;
    }

    public void setId(int id) {
        Id = id;
    }

    public String getFolio() {
        return Folio;
    }

    public void setFolio(String folio) {
        Folio = folio;
    }

    public String getAlmacen() {
        return Almacen;
    }

    public void setAlmacen(String alamacen) {
        Almacen = alamacen;
    }
}
